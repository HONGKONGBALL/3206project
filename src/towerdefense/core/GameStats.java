/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Counts enemies killed and escaped and waves cleared.
 */
package towerdefense.core;

import towerdefense.entity.enemy.Enemy;

/** Accumulates statistics from world events for one game. */
public final class GameStats implements GameListener {
    private int kills;
    private int escaped;
    private int wavesCleared;

    /** Counts a defeated enemy. */
    @Override
    public void onEnemyKilled(Enemy enemy) {
        kills++;
    }

    /** Counts an enemy that reached the base. */
    @Override
    public void onEnemyEscaped(Enemy enemy) {
        escaped++;
    }

    /** Counts a completed wave. */
    @Override
    public void onWaveCleared(int wave) {
        wavesCleared++;
    }

    /** Keeps the final counters available to the results screen. */
    @Override
    public void onGameEnded(boolean victory) {
    }

    /** Returns the number of defeated enemies. */
    public int getKills() {
        return kills;
    }

    /** Returns the number of enemies that reached the base. */
    public int getEscaped() {
        return escaped;
    }

    /** Returns the number of completed waves. */
    public int getWavesCleared() {
        return wavesCleared;
    }

    /** Clears the counters for a fresh game. */
    public void reset() {
        restore(0, 0, 0);
    }

    void restore(int kills, int escaped, int wavesCleared) {
        this.kills = kills;
        this.escaped = escaped;
        this.wavesCleared = wavesCleared;
    }

    /** Receives a shell impact at the given map position. */
    @Override
    public void onBlast(double x, double y) {
        // Combat totals are recorded by the enemy events.
    }
}
