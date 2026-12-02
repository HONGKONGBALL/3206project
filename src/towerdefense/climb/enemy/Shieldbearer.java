/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the Shieldbearer climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The Shieldbearer form of the climb roster. */
public final class Shieldbearer extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public Shieldbearer(PathRoute route, WaveStats stats) {
        super(Form.SHIELDBEARER, route, stats);
        setShield(stats.shield());
    }
}
