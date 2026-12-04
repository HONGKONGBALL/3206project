/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Builds the ordered spawn schedule for one climb floor.
 */
package towerdefense.climb;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.IntFunction;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Share;
import towerdefense.core.SpawnGroup;

/** Generates regular groups and the free boss from the act's pattern table. */
public final class WaveGenerator {
    private WaveGenerator() {
    }

    /** Returns a floor schedule using only the supplied random source. */
    public static List<SpawnGroup> generate(int floor, int waves, Act act, double budgetFactor,
                                            boolean champions, Random random) {
        return generate(floor, waves, act, budgetFactor, champions, wave -> random);
    }

    /** Returns a floor schedule using the individual random stream for each wave. */
    public static List<SpawnGroup> generate(int floor, int waves, Act act, double budgetFactor,
                                            boolean champions, IntFunction<Random> streams) {
        List<SpawnGroup> groups = new ArrayList<>();
        int pattern = 0;
        for (int wave = 1; wave <= waves; wave++) {
            if (act == Act.SUMMIT) {
                pattern = wave - 1;
            } else if (wave > 1) {
                int unlocked = ClimbConfig.FIRST_UNLOCKED + (floor - 1) % ClimbConfig.ACT_LENGTH;
                int draw = streams.apply(wave).nextInt(unlocked - 1);
                pattern = draw < pattern ? draw : draw + 1;
            }
            boolean boss = wave == waves && (floor % ClimbConfig.ACT_LENGTH == 0 || act == Act.SUMMIT);
            long base = Math.round(ClimbConfig.BASE_BUDGET * (1 + ClimbConfig.FLOOR_BUDGET * (floor - 1))
                    * (1 + ClimbConfig.WAVE_BUDGET * (wave - 1)));
            long budget = Math.round(base * budgetFactor);
            if (boss) {
                budget = Math.round(budget * ClimbConfig.BOSS_SHARE);
            }
            for (int k = 0; k < act.groups(pattern); k++) {
                Share share = act.share(pattern, k);
                groups.add(new SpawnGroup(wave, share.form(), share.count(budget), share.form().getInterval(),
                        ClimbConfig.GROUP_DELAY * k, floor, champions && k == 0));
            }
            if (act == Act.SUMMIT && wave == 3)
                groups.add(new SpawnGroup(wave, act.boss(), 1, 0, 0, floor, false));
            if (act == Act.SUMMIT && wave == 6)
                groups.add(new SpawnGroup(wave, ClimbConfig.Form.ENVOY, 7, 1.6, .5, floor, false));
            if (boss) {
                groups.add(new SpawnGroup(wave, act.boss(), 1, 0, 0, floor, false));
            }
        }
        return groups;
    }
}
