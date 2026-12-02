/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Schedules each group against the current wave clock.
 */
package towerdefense.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.enemy.Enemy;
import towerdefense.climb.ClimbConfig.Form;

/** Spawns due enemies in file order using elapsed simulation time. */
public final class WaveManager {
    private final List<SpawnGroup> groups;
    private final EnemyFactory factory;
    private final List<Enemy> scheduledImps = new ArrayList<>();
    private final int[] spawned;
    private final int totalWaves;
    private int currentWave;
    private double time;
    private int tick;
    private final int[] dueTicks;

    /** Stores the level schedule and its route-specific factory. */
    public WaveManager(List<SpawnGroup> groups, EnemyFactory factory) {
        this.groups = new ArrayList<>(groups);
        this.factory = factory;
        spawned = new int[groups.size()];
        dueTicks = new int[groups.size()];
        int last = 0;
        for (SpawnGroup group : groups) {
            last = Math.max(last, group.getWave());
        }
        totalWaves = last;
    }

    /** Returns the spawn groups for a wave in file order. */
    public List<SpawnGroup> getGroups(int wave) {
        List<SpawnGroup> result = new ArrayList<>();
        for (SpawnGroup group : groups) {
            if (group.getWave() == wave) {
                result.add(group);
            }
        }
        return result;
    }

    /** Starts the next wave at time zero. */
    public void startNextWave() {
        currentWave++;
        time = 0;
        tick = 0;
        scheduledImps.clear();
        Arrays.fill(spawned, 0);
    }

    /** Releases every enemy due at the start of this simulation step. */
    public void update(double dt, World world) {
        boolean climb = world.usesClimbOrder();
        if (climb) {
            if (tick == 0) {
                for (int i = 0; i < groups.size(); i++) {
                    dueTicks[i] = groups.get(i).dueTick(0);
                }
            }
            spawnDue(world, true, true);
        }
        spawnDue(world, climb, false);
        tick++;
        time += dt;
    }

    private void spawnDue(World world, boolean climb, boolean bosses) {
        int groupIndex = 0;
        for (int i = 0; i < groups.size(); i++) {
            SpawnGroup group = groups.get(i);
            if (group.getWave() != currentWave) {
                continue;
            }
            if (!climb || group.getType().isBoss() == bosses) {
                while (spawned[i] < group.getCount() && due(i, group, climb)) {
                    Enemy enemy = factory.create(group, spawned[i]++, groupIndex);
                    if (group.getType() == Form.IMP) scheduledImps.add(enemy);
                    world.addEnemy(enemy);
                    if (climb && spawned[i] < group.getCount()) {
                        dueTicks[i] = group.dueTick(spawned[i]);
                    }
                }
            }
            groupIndex++;
        }
    }

    private boolean due(int index, SpawnGroup group, boolean climb) {
        if (climb) {
            return tick >= dueTicks[index];
        }
        return time + GameConfig.TIME_EPSILON >= group.getStartDelay() + spawned[index] * group.getInterval();
    }

    /** Returns whether every group of the current wave has finished spawning. */
    public boolean isSpawningFinished() {
        for (int i = 0; i < groups.size(); i++) {
            SpawnGroup group = groups.get(i);
            if (group.getWave() == currentWave && spawned[i] < group.getCount()) {
                return false;
            }
        }
        return true;
    }

    int impVictoryScore() {
        int survivors = 0;
        for (Enemy imp : scheduledImps) {
            if (imp.isAlive()) survivors++;
        }
        for (int i = 0; i < groups.size(); i++) {
            SpawnGroup group = groups.get(i);
            if (group.getWave() == currentWave && group.getType() == Form.IMP) {
                survivors += group.getCount() - spawned[i];
            }
        }
        return survivors * Form.IMP.getGold() * GameConfig.SCORE_PER_REWARD_GOLD;
    }

    void cancelSpawns() {
        for (int i = 0; i < groups.size(); i++) spawned[i] = groups.get(i).getCount();
    }

    /** Returns zero before play and the latest wave number during play. */
    public int getCurrentWave() {
        return currentWave;
    }

    /** Returns the final wave number in the level file. */
    public int getTotalWaves() {
        return totalWaves;
    }

    /** Returns the schedule to its state before the first wave. */
    public void reset() {
        restore(0);
    }

    void restore(int wave) {
        currentWave = wave;
        time = 0;
        tick = 0;
        scheduledImps.clear();
        Arrays.fill(spawned, 0);
    }
}
