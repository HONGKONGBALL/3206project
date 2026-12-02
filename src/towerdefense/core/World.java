/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns one game's map, player and enemies and advances them in frame order.
 */
package towerdefense.core;

import java.util.List;
import towerdefense.entity.GameObjectManager;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.GameMap;

/** The simulation shared by the game thread and the display. */
public final class World {
    private final GameMap map;
    private final Player player = new Player();
    private final GameObjectManager<Enemy> enemies = new GameObjectManager<>();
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

    /** Advances the active simulation by dt seconds and resolves the end of the frame. */
    public void update(double dt) {
        if (state != GameState.BUILD && state != GameState.WAVE) {
            return;
        }
        enemies.updateAll(dt, this);
        enemies.commit();
        if (player.getLives() == 0) {
            state = GameState.GAME_OVER;
        }
    }
}
