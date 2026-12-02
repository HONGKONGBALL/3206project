/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores one group of enemies from the wave file.
 */
package towerdefense.core;

import towerdefense.entity.enemy.EnemyType;

/** The immutable schedule for one group in one wave. */
public final class SpawnGroup {
    private final int wave;
    private final EnemyType type;
    private final int count;
    private final double interval;
    private final double startDelay;

    /** Records a group and its timing in seconds. */
    public SpawnGroup(int wave, EnemyType type, int count, double interval, double startDelay) {
        this.wave = wave;
        this.type = type;
        this.count = count;
        this.interval = interval;
        this.startDelay = startDelay;
    }

    /** Returns the wave number. */
    public int getWave() {
        return wave;
    }

    /** Returns the enemy type. */
    public EnemyType getType() {
        return type;
    }

    /** Returns the number of enemies. */
    public int getCount() {
        return count;
    }

    /** Returns the time between spawns. */
    public double getInterval() {
        return interval;
    }

    /** Returns the time of the first spawn. */
    public double getStartDelay() {
        return startDelay;
    }
}
