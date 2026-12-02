/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Generates the ordered spawn schedule for a Tower Climb floor.
 */
package towerdefense.rogue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.core.GameConfig;
import towerdefense.core.SpawnGroup;
import towerdefense.entity.enemy.EnemyType;

/** Generates budgeted waves from the patterns unlocked on a floor. */
public final class WaveGenerator {
    private static final EnemyType[] UNITS = {EnemyType.GRUNT, EnemyType.RUNNER, EnemyType.TANK};

    private WaveGenerator() {
    }

    /** Returns the floor's spawn groups in wave and spawn order. */
    public static List<SpawnGroup> generate(int floor, Curse curse, Random random) {
        List<SpawnGroup> groups = new ArrayList<>();
        int waves = waveCount(floor);
        int patterns = GameConfig.roguePatternCount(floor);
        double base = GameConfig.ROGUE_BASE_BUDGET * (1 + GameConfig.ROGUE_BUDGET_PER_FLOOR * (floor - 1));
        for (int wave = GameConfig.FIRST_WAVE; wave <= waves; wave++) {
            int pattern = 0;
            if (floor != GameConfig.ROGUE_FIRST_FLOOR || wave != GameConfig.FIRST_WAVE) {
                pattern = random.nextInt(patterns);
            }
            double budget = base * (1 + GameConfig.ROGUE_BUDGET_PER_WAVE * (wave - 1)) * curse.countFactor();
            double delay = 0;
            if (wave == waves && floor % GameConfig.ROGUE_BOSS_EVERY == 0) {
                groups.add(new SpawnGroup(wave, EnemyType.BOSS, floor / GameConfig.ROGUE_BOSS_EVERY,
                        GameConfig.ROGUE_BOSS_INTERVAL, delay));
                delay += GameConfig.ROGUE_GROUP_DELAY;
            }
            addPattern(groups, wave, pattern, budget, delay);
        }
        return groups;
    }

    private static void addPattern(List<SpawnGroup> groups, int wave, int pattern, double budget, double delay) {
        for (int unit = 0; unit < UNITS.length; unit++) {
            double share = GameConfig.roguePatternShare(pattern, unit);
            if (share > 0) {
                long rounded = Math.round(share * budget / GameConfig.rogueUnitCost(unit));
                int count = (int) Math.max(GameConfig.ROGUE_MIN_GROUP, rounded);
                groups.add(new SpawnGroup(wave, UNITS[unit], count, GameConfig.rogueSpawnInterval(unit), delay));
                delay += GameConfig.ROGUE_GROUP_DELAY;
            }
        }
    }

    private static int waveCount(int floor) {
        if (floor >= GameConfig.ROGUE_LATE_FLOOR) {
            return GameConfig.ROGUE_WAVES_LATE;
        }
        if (floor >= GameConfig.ROGUE_MID_FLOOR) {
            return GameConfig.ROGUE_WAVES_MID;
        }
        return GameConfig.ROGUE_WAVES_EARLY;
    }
}
