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
    private int championKills;
    private boolean bossKilled;
    private int eligibleGold;

    /** Returns the wallet eligible for savings immediately before final wave income. */
    public int getEligibleGold() {
        return eligibleGold;
    }

    void snapshotWallet(Player player) {
        eligibleGold = player.eligibleGold();
    }

    /** Returns the number of designated Champions defeated this floor. */
    public int getChampionKills() {
        return championKills;
    }

    /** Returns whether this floor's boss was defeated. */
    public boolean wasBossKilled() {
        return bossKilled;
    }

    /** Counts a defeated enemy. */
    @Override
    public void onEnemyKilled(Enemy enemy) {
        kills++;
        if (enemy.isChampion()) championKills++;
        bossKilled |= enemy.isBoss();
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
        championKills = 0;
        bossKilled = false;
        eligibleGold = 0;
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
