/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies the DireWolf roster statistics.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The DireWolf form of the climb roster. */
public final class DireWolf extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public DireWolf(PathRoute route, WaveStats stats) {
        super(Form.DIRE_WOLF, route, stats);
    }
}
