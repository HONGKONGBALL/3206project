/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises the first preregistered use of an economic relic in each fork.
 */
package towerdefense.climb.sim;

import java.util.Set;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.TowerActions;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

final class TransactionProbe {
    private static final Set<String> RELICS = Set.of("QUARTERMASTER", "SCRAP_DEALER", "APPRENTICE",
            "MASTER_SMITH", "EARLY_BIRD", "EMBER_PURSE");
    private final String option;
    private boolean active;
    private int floor;
    private int wave;
    private int shardsAtEntry;
    private int opportunities;
    private int uses;
    private int callPayment;
    private int settlement;
    private String identity = "";
    private String description = "";

    TransactionProbe(String option) { this.option = option; }

    void enter(ClimbRun run, boolean forked) {
        active = forked && RELICS.contains(option) && opportunities == 0;
        floor = run.getFloor();
        wave = 1;
        shardsAtEntry = run.getShards();
    }

    static boolean economic(String name) { return RELICS.contains(name) || name.equals("TITHE"); }

    int opportunities() { return opportunities; }
    int uses() { return uses; }
    String identity() { return identity; }
    String description() { return description; }
    int callPayment() { return callPayment; }
    int settlement() { return settlement; }
    boolean deadlinePending() { return active && option.equals("EARLY_BIRD"); }

    void deadline(ClimbRun run) {
        if (!deadlinePending()) return;
        World world = run.getWorld();
        if (world.getState() != GameState.BUILD) return;
        double remaining = world.getSecondsToNextWave();
        double half = (world.getCurrentWave() == 0 ? GameConfig.FIRST_WAVE_DELAY : GameConfig.NEXT_WAVE_DELAY) / 2;
        if (remaining > half + GameConfig.TIME_EPSILON) return;
        int gold = world.getPlayer().getGold();
        run.getCommands().enqueue(CommandAction.CALL, reason -> {
            if (!reason.isEmpty()) throw new IllegalStateException(reason);
        });
        run.getCommands().drain();
        callPayment = world.getPlayer().getGold() - gold;
        record(true, "CALL", "CALL remaining=" + half + " income=" + callPayment);
    }

    void settled(ClimbRun run) {
        if (!active || !option.equals("EMBER_PURSE") || run.getFloorsCleared() < floor) return;
        settlement = run.getShards() - shardsAtEntry;
        wave = run.getWorld().getCurrentWave();
        record(true, "SETTLE", "SETTLE shards=" + settlement);
    }

    void purchased(ShopMove move) {
        if (active && option.equals("QUARTERMASTER") && move.build()) record(true, move.identity(), move.description());
    }

    private void record(boolean used, String transaction, String detail) {
        opportunities++;
        if (used) uses++;
        identity = "floor=" + floor + " wave=" + wave + " " + transaction;
        description = "floor=" + floor + " wave=" + wave + " " + detail;
        active = false;
    }

    boolean spend(World world, BoardValue board, ShopPolicy.Input input, ShopPolicy shop, boolean firstDecision) {
        if (!active) return false;
        wave = world.getCurrentWave() + 1;
        if (option.equals("SCRAP_DEALER") && firstDecision && wave > 1) {
            return redeploy(world, board, input, shop);
        }
        if (!option.equals("APPRENTICE") && !option.equals("MASTER_SMITH")) return false;
        ShopMove use = craft(world);
        if (use == null) return false;
        boolean funded = world.getPlayer().getGold() >= use.price();
        record(funded, use.identity(), (funded ? "purchase " : "hold ") + use.description());
        if (funded) {
            use.apply(input);
            shop.accepted(use);
        }
        return funded;
    }

    private ShopMove craft(World world) {
        ShopMove first = null;
        TowerActions actions = world.getTowerActions();
        for (Tower tower : world.getTowers()) {
            ClimbTower t = (ClimbTower) tower;
            if (t.isHybrid() || !t.isMaxLevel()) continue;
            int site = BoardValue.site(tower);
            if (option.equals("APPRENTICE") && t.getMastery() == null) {
                for (Mastery m : actions.masteryChoices(t)) {
                    ShopMove use = new ShopMove(CommandAction.MASTER, t.getType(), m, false,
                            site, -1, actions.getMasteryCost(m), 0);
                    if (use.beats(first)) first = use;
                }
            }
            if (option.equals("MASTER_SMITH")) {
                for (Tower partner : actions.fusionPartners(t)) {
                    ClimbTower product = ClimbTower.fusionOf(t, (ClimbTower) partner);
                    ShopMove use = new ShopMove(CommandAction.FUSE, product.getType(), null, product.isStandard(),
                            site, BoardValue.site(partner), actions.getFusionCost(), 0);
                    if (use.beats(first)) first = use;
                }
            }
        }
        return first;
    }

    private boolean redeploy(World world, BoardValue board, ShopPolicy.Input input, ShopPolicy shop) {
        Tower sell = null;
        for (Tower t : world.getTowers()) {
            if (!t.getType().isClimbBase() || !t.aimsAtTargets() || t.getLevel() != 1
                    || world.getTowerActions().getPaid(t) != t.getType().getCost()) continue;
            if (sell == null || BoardValue.site(t) < BoardValue.site(sell)) sell = t;
        }
        if (sell == null) return false;
        TowerType type = sell.getType();
        int site = -1;
        int roads = -1;
        for (int i = 0; i < RoadFootprints.COLS * RoadFootprints.ROWS; i++) {
            if (!world.canPlace(i % RoadFootprints.COLS, i / RoadFootprints.COLS)) continue;
            int count = board.buildCount(type, i, -1);
            if (count > roads) {
                site = i;
                roads = count;
            }
        }
        if (site < 0) return false;
        ShopMove buy = new ShopMove(CommandAction.BUILD, type, null, false, site, -1, world.getBuildCost(type), 0);
        int refund = world.getTowerActions().getRefund(sell);
        boolean funded = world.getPlayer().getGold() + refund >= buy.price();
        record(funded, "SELL " + sell.getCol() + "," + sell.getRow() + " " + buy.identity(), (funded ? "sell " : "hold sale ") + sell.getCol() + "," + sell.getRow()
                + " refund=" + refund + " redeploy=" + buy.description());
        if (funded) {
            input.apply(CommandAction.SELL, Integer.toString(sell.getCol()), Integer.toString(sell.getRow()));
            buy.apply(input);
            shop.accepted(buy);
        }
        return funded;
    }
}
