/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Schedules a repeating ability on a living climb enemy.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.World;
import towerdefense.map.PathRoute;

/** A climb form whose ability fires at fixed simulation intervals. */
abstract class PeriodicEnemy extends ClimbEnemy {
    private final int period;

    PeriodicEnemy(Form form, PathRoute route, WaveStats stats, double interval) {
        super(form, route, stats);
        period = ClimbConfig.ticks(interval);
    }

    /** Releases each pulse at its scheduled age before attacks and movement. */
    @Override
    public void resolveAbility(World world) {
        if (ageTicks() > 0 && ageTicks() % period == 0) {
            pulse(world);
        }
    }

    /** Releases the ability at the current lane position. */
    protected abstract void pulse(World world);
}
