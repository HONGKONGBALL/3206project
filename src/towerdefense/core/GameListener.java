/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines notifications for combat, waves and the end of a game.
 */
package towerdefense.core;

import towerdefense.entity.enemy.Enemy;

/** Receives simulation events in registration order. */
public interface GameListener {
    /** Called when a shell explodes at the given map position. */
    void onBlast(double x, double y);

    /** Called after a kill has been rewarded. */
    void onEnemyKilled(Enemy enemy);

    /** Called after the enemy reaches the base and costs lives. */
    void onEnemyEscaped(Enemy enemy);

    /** Called after the wave rewards have been paid. */
    void onWaveCleared(int wave);

    /** Called after the game reaches its final state. */
    void onGameEnded(boolean victory);
}
