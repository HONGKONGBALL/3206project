/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies the Imp roster statistics.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The Imp form of the climb roster. */
public final class Imp extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public Imp(PathRoute route, WaveStats stats) {
        super(Form.IMP, route, stats);
    }
}
