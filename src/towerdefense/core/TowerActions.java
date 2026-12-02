/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Resolves tower placement, upgrades, fusion and sales on the map.
 */
package towerdefense.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.fx.Burst;
import towerdefense.entity.fx.Particles;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.exception.InvalidActionException;
import towerdefense.exception.InvalidPlacementException;
import towerdefense.map.TileType;

/** Resolves tower placement, upgrades, fusion and sales on the map. */
public final class TowerActions {
    // Neighbours in fusion priority order: north, east, south, west.
    private static final int[][] FUSION_OFFSETS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final ClimbEconomy economy = new ClimbEconomy();
    private int nextTowerId;
    private final World world;
    private final GameObjectManager<Tower> towers;

    TowerActions(World world, GameObjectManager<Tower> towers) {
        this.world = world;
        this.towers = towers;
    }

    /** Returns whether the tile is buildable and unoccupied. */
    boolean canPlace(int col, int row) { return placementProblem(col, row) == null; }

    /** Reports the reason a tile cannot be used for building. */
    void checkPlacement(int col, int row) throws InvalidPlacementException {
        String problem = placementProblem(col, row);
        if (problem != null) {
            throw new InvalidPlacementException(problem);
        }
    }

    void reset() {
        economy.reset();
        nextTowerId = 0;
    }

    private int countdown() {
        return world.getState() == GameState.BUILD ? world.getCurrentWave() : -1;
    }

    /** Returns whether this floor has consumed its first accepted build. */
    public boolean hasBuiltThisFloor() { return economy.hasBuiltThisFloor(); }

    int buildCost(TowerType type) {
        Modifier modifier = world.getModifier();
        int price = modifier.buildCost(type, type.getCost());
        return world.isClimbBattle() ? economy.buildCost(modifier, price) : price;
    }

    /** Builds a tower after its tile and payment have been accepted. */
    Tower placeTower(TowerType type, int col, int row)
            throws InvalidPlacementException, InsufficientGoldException {
        checkPlacement(col, row);
        if (!world.getBuildTypes().contains(type) || (world.isClimbBattle() && !type.isClimbBase())) {
            throw new InvalidPlacementException("Choose a tower from the available blueprints.");
        }
        int price = buildCost(type);
        int proceeds = world.getPlayer().payForTower(price);
        Tower tower = type.create(col, row, world.getModifier());
        towers.add(tower);
        towers.commit();
        if (world.isClimbBattle()) {
            tower.assignCreationId(nextTowerId++);
            economy.built(tower, price, proceeds, countdown());
            resetClock(tower);
        }
        world.addEffect(Burst.dust(tower.getX(), tower.getY()));
        return tower;
    }

    /** Pays for the next level and upgrades the selected tower. */
    void upgradeTower(Tower tower) throws InvalidActionException, InsufficientGoldException {
        checkTowerAction(tower);
        if (tower.isMaxLevel()) {
            throw new InvalidActionException("This tower is already at its maximum level.");
        }
        int price = tower.getUpgradeCost();
        int proceeds = world.getPlayer().payForTower(price);
        tower.upgrade();
        if (world.isClimbBattle()) {
            economy.paid(tower, price, proceeds, countdown());
            resetClock(tower);
        }
    }

    private void resetClock(Tower tower) {
        ((ClimbTower) tower).resetClock(world, world.getState() == GameState.WAVE);
    }

    /** Returns actual investment including both parents and any fusion fee. */
    public int getPaid(Tower tower) { return economy.paid(tower); }

    /** Quotes the current refund for the selected tower. */
    public int getRefund(Tower tower) {
        return world.isClimbBattle() ? economy.refund(tower, world.getModifier(), countdown()) : tower.getSellValue();
    }

    /** Quotes a sale in the underlying countdown or combat phase while inspecting a tower. */
    public int getInspectionRefund(Tower tower) {
        if (world.isClimbBattle() && world.getState() == GameState.PAUSED && world.getSecondsToNextWave() > 0) {
            return economy.refund(tower, world.getModifier(), world.getCurrentWave());
        }
        return getRefund(tower);
    }

    /** Lists the two named specializations for this base tower in choice order. */
    public List<Mastery> masteryChoices(Tower tower) {
        if (!(tower instanceof ClimbTower) || ((ClimbTower) tower).isHybrid()) { return List.of(); }
        return Arrays.stream(Mastery.values()).filter(m -> m.getType() == tower.getType()).toList();
    }

    /** Quotes the mastery price after discounts. */
    public int getMasteryCost(Mastery mastery) { return world.getModifier().masteryCost(mastery.getCost()); }

    /** Quotes the fusion fee after discounts. */
    public int getFusionCost() { return world.getModifier().fusionCost(ClimbConfig.FUSION_FEE); }

    /** Returns the reason a mastery cannot be bought, or an empty string when available. */
    public String masteryLockReason(Tower tower, Mastery mastery) {
        String problem = masteryProblem(tower, mastery);
        return problem.isEmpty() ? paymentProblem(getMasteryCost(mastery)) : problem;
    }

    private String masteryProblem(Tower tower, Mastery mastery) {
        String problem = actionProblem(tower);
        if (!problem.isEmpty()) { return problem; }
        if (!(tower instanceof ClimbTower)) { return "Choose a climb tower."; }
        ClimbTower climb = (ClimbTower) tower;
        if (climb.isHybrid()) { return "Fusion results are terminal."; }
        if (climb.getLevel() != GameConfig.MAX_TOWER_LEVEL) { return "Upgrade to level 3."; }
        if (climb.getMastery() != null) { return "This tower already has a mastery."; }
        if (mastery == null || mastery.getType() != climb.getType()) { return "Choose a mastery for this tower."; }
        return "";
    }

    private String paymentProblem(int fee) {
        int gold = world.getPlayer().getGold();
        return fee > gold ? new InsufficientGoldException(fee, gold).getMessage() : "";
    }

    void masterTower(Tower tower, Mastery mastery) throws InvalidActionException, InsufficientGoldException {
        String reason = masteryProblem(tower, mastery);
        if (!reason.isEmpty()) { throw new InvalidActionException(reason); }
        int price = getMasteryCost(mastery);
        int proceeds = world.getPlayer().payForTower(price);
        ((ClimbTower) tower).selectMastery(mastery);
        economy.paid(tower, price, proceeds, countdown());
        resetClock(tower);
    }

    /** Lists every eligible neighbour clockwise from north, including unaffordable recipes. */
    public List<Tower> fusionPartners(Tower tower) {
        List<Tower> partners = new ArrayList<>();
        if (!towers.getObjects().contains(tower) || !tower.isMaxLevel()) { return List.of(); }
        for (int[] offset : FUSION_OFFSETS) {
            Tower partner = getTowerAt(tower.getCol() + offset[0], tower.getRow() + offset[1]);
            boolean matches = tower instanceof ClimbTower ? ClimbTower.canFuse((ClimbTower) tower, partner)
                    : partner != null && tower.getLevel() == GameConfig.MAX_TOWER_LEVEL
                    && partner.getType() == tower.getType() && partner.getLevel() == GameConfig.MAX_TOWER_LEVEL;
            if (matches) { partners.add(partner); }
        }
        return List.copyOf(partners);
    }

    private String recipeProblem(Tower tower, Tower partner) {
        String selection = actionProblem(tower);
        if (!selection.isEmpty()) { return selection; }
        if (!(tower instanceof ClimbTower) || !(partner instanceof ClimbTower)
                || !fusionPartners(tower).contains(partner)) {
            return "Select an adjacent level 3 tower with a matching fusion recipe.";
        }
        return "";
    }

    /** Returns the pair's lock reason or an empty string if the purchase can proceed. */
    public String fusionLockReason(Tower tower, Tower partner) {
        String problem = recipeProblem(tower, partner);
        return problem.isEmpty() ? paymentProblem(getFusionCost()) : problem;
    }

    /** Describes the result and both parents using the same recipe as the purchase. */
    public String previewFusion(Tower tower, Tower partner) throws InvalidActionException {
        return getFusionQuote(tower, partner).getDescription();
    }

    /** Captures a typed confirmation for the selected pair, including its discounted fee. */
    public FusionQuote getFusionQuote(Tower tower, Tower partner) throws InvalidActionException {
        String problem = recipeProblem(tower, partner);
        if (!problem.isEmpty()) { throw new InvalidActionException(problem); }
        return new FusionQuote((ClimbTower) tower, (ClimbTower) partner, getFusionCost());
    }

    Tower fuseTowers(Tower selected, Tower partner) throws InvalidActionException, InsufficientGoldException {
        String problem = recipeProblem(selected, partner);
        if (!problem.isEmpty()) { throw new InvalidActionException(problem); }
        ClimbTower result = ClimbTower.fusionOf((ClimbTower) selected, (ClimbTower) partner);
        int fee = getFusionCost();
        int proceeds = world.getPlayer().payForTower(fee);
        result.assignCreationId(nextTowerId++);
        economy.fused(selected, partner, result, fee, proceeds, countdown());
        selected.markDead();
        partner.markDead();
        towers.add(result);
        towers.commit();
        resetClock(result);
        showFusion(result);
        showFusion(partner);
        return result;
    }

    /** Finds the first matching level-three neighbour in fusion priority order. */
    Optional<Tower> findFusionPartner(Tower tower) {
        return fusionPartners(tower).stream().findFirst();
    }

    /** Merges the selected tower and its first eligible neighbour into one Elite tower. */
    void fuseTower(Tower tower) throws InvalidActionException {
        checkTowerAction(tower);
        if (tower instanceof ClimbTower) {
            throw new InvalidActionException("Select a fusion partner and confirm the recipe.");
        }
        if (tower.isElite()) {
            throw new InvalidActionException("This tower is already Elite.");
        }
        if (tower.getLevel() < GameConfig.MAX_TOWER_LEVEL) {
            throw new InvalidActionException("Upgrade this tower to level 3 before fusing.");
        }
        Tower partner = findFusionPartner(tower).orElseThrow(() ->
                new InvalidActionException("Fusion needs an adjacent level 3 tower of the same type."));
        tower.fuseWith(partner);
        partner.markDead();
        towers.commit();
        showFusion(tower);
        showFusion(partner);
    }

    private void showFusion(Tower tower) {
        world.addEffect(Burst.dust(tower.getX(), tower.getY()));
        world.addEffect(Particles.hit(tower.getX(), tower.getY(), world.getHitVariant()));
    }

    /** Removes the selected tower and returns the gold credited to the player. */
    int sellTower(Tower tower) throws InvalidActionException {
        checkTowerAction(tower);
        int refund = getRefund(tower);
        int proceeds = world.isClimbBattle() ? economy.sold(tower, refund, countdown()) : 0;
        tower.markDead();
        towers.commit();
        world.getPlayer().refund(refund, proceeds);
        return refund;
    }

    private void checkTowerAction(Tower tower) throws InvalidActionException {
        String reason = actionProblem(tower);
        if (!reason.isEmpty()) { throw new InvalidActionException(reason); }
    }

    private String actionProblem(Tower tower) {
        if (world.getState() != GameState.BUILD && world.getState() != GameState.WAVE) {
            return "Tower actions require the build phase or an active wave.";
        }
        if (!towers.getObjects().contains(tower)) {
            return "Select a tower on the map.";
        }
        return "";
    }

    private String placementProblem(int col, int row) {
        if (world.getState() == GameState.PAUSED) {
            return "Resume the game to build.";
        }
        if (world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) {
            return "Restart the game to build.";
        }
        if (col < 0 || row < 0 || col >= GameConfig.MAP_COLS || row >= GameConfig.MAP_ROWS) {
            return "Choose a tile inside the map.";
        }
        TileType tile = world.getMap().getTile(col, row);
        if (tile.isWalkable()) {
            return "Keep the path clear for enemies.";
        }
        if (!tile.isBuildable()) {
            return "This tile is blocked.";
        }
        return getTowerAt(col, row) == null ? null : "A tower already occupies this tile.";
    }

    /** Returns the tower on the given tile, or null for an empty tile. */
    Tower getTowerAt(int col, int row) {
        for (Tower tower : towers.getObjects()) {
            if (tower.getCol() == col && tower.getRow() == row) {
                return tower;
            }
        }
        return null;
    }
}
