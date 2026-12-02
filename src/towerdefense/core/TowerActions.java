/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Resolves tower placement, upgrades, fusion and sales on the map.
 */
package towerdefense.core;

import java.util.Optional;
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
final class TowerActions {
    // Neighbours in fusion priority order: north, east, south, west.
    private static final int[][] FUSION_OFFSETS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final World world;
    private final GameObjectManager<Tower> towers;

    TowerActions(World world, GameObjectManager<Tower> towers) {
        this.world = world;
        this.towers = towers;
    }

    /** Returns whether the tile is buildable and unoccupied. */
    boolean canPlace(int col, int row) {
        return placementProblem(col, row) == null;
    }

    /** Reports the reason a tile cannot be used for building. */
    void checkPlacement(int col, int row) throws InvalidPlacementException {
        String problem = placementProblem(col, row);
        if (problem != null) {
            throw new InvalidPlacementException(problem);
        }
    }

    /** Builds a tower after its tile and payment have been accepted. */
    Tower placeTower(TowerType type, int col, int row)
            throws InvalidPlacementException, InsufficientGoldException {
        checkPlacement(col, row);
        world.getPlayer().spend(world.getBuildCost(type));
        Tower tower = type.create(col, row, world.getModifier());
        towers.add(tower);
        towers.commit();
        world.addEffect(Burst.dust(tower.getX(), tower.getY()));
        return tower;
    }

    /** Pays for the next level and upgrades the selected tower. */
    void upgradeTower(Tower tower) throws InvalidActionException, InsufficientGoldException {
        checkTowerAction(tower);
        if (tower.isMaxLevel()) {
            throw new InvalidActionException("This tower is already at its maximum level.");
        }
        world.getPlayer().spend(tower.getUpgradeCost());
        tower.upgrade();
    }

    /** Finds the first matching level-three neighbour in fusion priority order. */
    Optional<Tower> findFusionPartner(Tower tower) {
        if (tower.getLevel() == GameConfig.MAX_TOWER_LEVEL) {
            for (int[] offset : FUSION_OFFSETS) {
                Tower partner = getTowerAt(tower.getCol() + offset[0], tower.getRow() + offset[1]);
                if (partner != null && partner.getType() == tower.getType()
                        && partner.getLevel() == GameConfig.MAX_TOWER_LEVEL) {
                    return Optional.of(partner);
                }
            }
        }
        return Optional.empty();
    }

    /** Merges the selected tower and its first eligible neighbour into one Elite tower. */
    void fuseTower(Tower tower) throws InvalidActionException {
        checkTowerAction(tower);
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
        int refund = tower.getSellValue();
        tower.markDead();
        towers.commit();
        world.getPlayer().earn(refund);
        return refund;
    }

    private void checkTowerAction(Tower tower) throws InvalidActionException {
        if (world.getState() != GameState.BUILD && world.getState() != GameState.WAVE) {
            throw new InvalidActionException("Tower actions require the build phase or an active wave.");
        }
        if (!towers.getObjects().contains(tower)) {
            throw new InvalidActionException("Select a tower on the map.");
        }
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
