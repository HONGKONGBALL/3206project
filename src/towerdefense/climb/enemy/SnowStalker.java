/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the SnowStalker climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.entity.enemy.Control;
import towerdefense.map.PathRoute;

/** The SnowStalker form of the climb roster. */
public final class SnowStalker extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public SnowStalker(PathRoute route, WaveStats stats) {
        super(Form.SNOW_STALKER, route, stats);
    }

    /** Resists slows, freezes and stuns. */
    @Override
    public boolean isImmune(Control control) {
        return control != Control.KNOCKBACK;
    }
}
