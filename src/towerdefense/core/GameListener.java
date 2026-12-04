/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines notifications for combat, waves and the end of a game.
 */
package towerdefense.core;

import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;

/** Receives simulation events in registration order. */
public interface GameListener {
    /** Drains input before an active or paused climb step. */
    default void beforeStep() { }
    /** Records one elapsed climb simulation step. */
    default void afterStep() { }

    /** Reports admission before this enemy can attack, move or take damage. */
    default void onEnemySpawned(Enemy enemy) { }

    /** Reports a weapon launch and its original target. */
    default void onTowerFired(Tower source, Enemy target) { }

    /** Reports HP removed by a hit and its credited tower to combat observers. */
    default void onEnemyDamaged(Enemy enemy, Tower source, double hpLost) {
    }

    /** Reports a tower sale after crediting the wallet. */
    default void onTowerSold(Tower tower, int refund) { }

    /** Called when a shell explodes at the given map position. */
    void onBlast(double x, double y);

    /** Called after a kill has been rewarded. */
    void onEnemyKilled(Enemy enemy);

    /** Called after the enemy reaches the base and costs lives. */
    void onEnemyEscaped(Enemy enemy);

    /** Reports that the sealed Warden broke the summit's outer wall; costs no lives. */
    default void onWallBroken(Enemy warden) { }

    /** Reports that the sealed Warden is shattering every tower near the outer gate, just before their refund. */
    default void onTowersShattered(Enemy warden) { }

    /** Called after the wave rewards have been paid. */
    void onWaveCleared(int wave);

    /** Called after the game reaches its final state. */
    void onGameEnded(boolean victory);
}
