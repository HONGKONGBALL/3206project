/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the Raider climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The Raider form of the climb roster. */
public final class Raider extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public Raider(PathRoute route, WaveStats stats) {
        super(Form.RAIDER, route, stats);
    }

    /** Returns the Raider armor. */
    @Override
    protected double armor() {
        return ClimbConfig.RAIDER_ARMOR;
    }
}
