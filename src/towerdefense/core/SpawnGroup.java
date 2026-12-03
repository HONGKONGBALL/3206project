/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores one group of enemies from the wave file.
 */
package towerdefense.core;

import java.math.BigDecimal;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.entity.enemy.EnemyKind;
import towerdefense.entity.enemy.EnemyType;
import towerdefense.map.PathRoute;

/** The immutable schedule for one group in one wave. */
public final class SpawnGroup {
    private final int wave;
    private final EnemyKind type;
    private final int floor;
    private final boolean champion;
    private final int count;
    private final double interval;
    private final double startDelay;

    /** Records a group and its timing in seconds. */
    public SpawnGroup(int wave, EnemyType type, int count, double interval, double startDelay) {
        this(wave, type, count, interval, startDelay, 1, false);
    }

    /** Records a floor group and whether its first enemy is a Champion. */
    public SpawnGroup(int wave, EnemyKind type, int count, double interval, double startDelay,
                      int floor, boolean champion) {
        this.floor = floor;
        this.champion = champion;
        this.wave = wave;
        this.type = type;
        this.count = count;
        this.interval = interval;
        this.startDelay = startDelay;
    }

    /** Bosses use lane zero. When all routes have separate entrances, each of the first
     * n waves uses its corresponding lane. Other spawns rotate by enemy and group index. */
    public int lane(int enemy, int group, List<PathRoute> lanes) {
        if (type.isBoss()) return 0;
        int n = lanes.size();
        if (n >= 2 && wave <= n && lanes.stream().map(route -> route.getTile(0)).distinct().count() == n) {
            return wave - 1;
        }
        return (enemy + group) % n;
    }

    int dueTick(int member) {
        BigDecimal offset = BigDecimal.valueOf(interval).multiply(BigDecimal.valueOf(member));
        return ClimbConfig.ticks(BigDecimal.valueOf(startDelay).add(offset).doubleValue());
    }

    /** Returns whether the indexed spawn is a Champion. */
    public boolean isChampion(int index) {
        return champion && index == 0;
    }

    /** Returns the floor used for health scaling. */
    public int getFloor() {
        return floor;
    }

    /** Returns the wave number. */
    public int getWave() {
        return wave;
    }

    /** Returns the enemy type. */
    public EnemyKind getType() {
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
