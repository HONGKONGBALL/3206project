/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns the level, player and game objects and resolves placement and combat.
 */
package towerdefense.core;

import java.util.List;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Projectile;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.exception.InvalidPlacementException;
import towerdefense.map.GameMap;
import towerdefense.map.TileType;

/** The simulation shared by the game thread and the display. */
public final class World {
    private final GameMap map;
    private final Player player = new Player();
    private final GameObjectManager<Enemy> enemies = new GameObjectManager<>();
    private final GameObjectManager<Tower> towers = new GameObjectManager<>();
    private final GameObjectManager<Projectile> projectiles = new GameObjectManager<>();
    private GameState state = GameState.BUILD;

    /** Creates an empty world on the supplied map. */
    public World(GameMap map) {
        this.map = map;
    }

    /** Returns the loaded map. */
    public GameMap getMap() {
        return map;
    }

    /** Returns the player who owns this game's resources. */
    public Player getPlayer() {
        return player;
    }

    /** Returns the current game phase. */
    public GameState getState() {
        return state;
    }

    /** Returns a read-only view of the enemies in insertion order. */
    public List<Enemy> getEnemies() {
        return enemies.getObjects();
    }

    /** Adds an enemy between frames or during the spawn step. */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
        enemies.commit();
    }

    /** Returns a read-only view of towers in placement order. */
    public List<Tower> getTowers() {
        return towers.getObjects();
    }

    /** Returns a read-only view of projectiles in launch order. */
    public List<Projectile> getProjectiles() {
        return projectiles.getObjects();
    }

    /** Queues a projectile to join at the end of this frame. */
    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    /** Returns whether the tile is buildable and unoccupied. */
    public boolean canPlace(int col, int row) {
        return placementProblem(col, row) == null;
    }

    /** Builds a tower after its tile and payment have been accepted. */
    public Tower placeTower(TowerType type, int col, int row)
            throws InvalidPlacementException, InsufficientGoldException {
        String problem = placementProblem(col, row);
        if (problem != null) {
            throw new InvalidPlacementException(problem);
        }
        player.spend(type.getCost());
        Tower tower = type.create(col, row);
        towers.add(tower);
        towers.commit();
        return tower;
    }

    private String placementProblem(int col, int row) {
        if (col < 0 || row < 0 || col >= GameConfig.MAP_COLS || row >= GameConfig.MAP_ROWS) {
            return "Choose a tile inside the map.";
        }
        TileType tile = map.getTile(col, row);
        if (tile.isWalkable()) {
            return "Keep the path clear for enemies.";
        }
        if (!tile.isBuildable()) {
            return "This tile is blocked.";
        }
        for (Tower tower : getTowers()) {
            if (tower.getCol() == col && tower.getRow() == row) {
                return "A tower already occupies this tile.";
            }
        }
        return null;
    }

    /** Applies damage and credits the player once when a living enemy is defeated. */
    public void damageEnemy(Enemy enemy, int amount) {
        enemy.takeDamage(amount);
        if (enemy.getHp() == 0 && enemy.isAlive()) {
            enemy.markDead();
            player.earn(enemy.getReward());
            player.addScore(enemy.getReward() * GameConfig.SCORE_PER_REWARD_GOLD);
        }
    }

    /** Advances the active simulation by dt seconds and resolves the end of the frame. */
    public void update(double dt) {
        if (state != GameState.BUILD && state != GameState.WAVE) {
            return;
        }
        enemies.updateAll(dt, this);
        towers.updateAll(dt, this);
        projectiles.updateAll(dt, this);
        enemies.commit();
        towers.commit();
        projectiles.commit();
        if (player.getLives() == 0) {
            state = GameState.GAME_OVER;
        }
    }
}
