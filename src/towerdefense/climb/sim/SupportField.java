/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Combines the strongest continuous slow and vulnerability at each road centre.
 */
package towerdefense.climb.sim;

import towerdefense.climb.tower.ClimbTowerConfig;

final class SupportField {
    private static final int CELLS = RoadFootprints.ROWS * RoadFootprints.COLS;
    private final int[] slow = new int[CELLS];
    private final int[] vulnerability = new int[CELLS];

    static double speed(int rank) {
        if (rank == 0) return 1;
        if (rank == 4) return ClimbTowerConfig.FROSTBITE_SLOW;
        return ClimbTowerConfig.chill(rank);
    }

    static double exposure(int rank) {
        if (rank == 0) return 0;
        if (rank == 4) return ClimbTowerConfig.BRITTLE_EXPOSURE;
        return ClimbTowerConfig.exposure(rank);
    }

    void cover(int[] road, int size, int slowRank, int exposureRank) {
        for (int j = 0; j < size; j++) {
            int i = road[j];
            slow[i] = Math.max(slow[i], slowRank);
            vulnerability[i] = Math.max(vulnerability[i], exposureRank);
        }
    }

    double added(int[] road, int size, int slowRank, int exposureRank, WaveValues values) {
        double gain = 0;
        for (int j = 0; j < size; j++) {
            int i = road[j];
            int afterSlow = Math.max(slowRank, slow[i]);
            int afterExposure = Math.max(exposureRank, vulnerability[i]);
            if (afterSlow != slow[i] || afterExposure != vulnerability[i]) {
                gain += values.support(afterSlow, afterExposure) - values.support(slow[i], vulnerability[i]);
            }
        }
        return gain;
    }

    double gainOver(SupportField before, WaveValues values) {
        double gain = 0;
        for (int i = 0; i < slow.length; i++) {
            if (before.slow[i] != slow[i] || before.vulnerability[i] != vulnerability[i]) {
                gain += values.support(slow[i], vulnerability[i]) - values.support(before.slow[i], before.vulnerability[i]);
            }
        }
        return gain;
    }
}
