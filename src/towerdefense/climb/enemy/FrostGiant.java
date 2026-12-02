/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the FrostGiant climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.entity.enemy.Control;
import towerdefense.entity.tower.Tower;
import towerdefense.map.PathRoute;

/** The FrostGiant form of the climb roster. */
public final class FrostGiant extends PeriodicEnemy {
    /** Spawns this form with its wave statistics. */
    public FrostGiant(PathRoute route, WaveStats stats) {
        super(Form.FROST_GIANT, route, stats, ClimbConfig.GIANT_INTERVAL);
    }

    /** Freezes towers inside its radius. */
    @Override
    protected void pulse(World world) {
        for (Tower tower : world.getTowers()) {
            if (Math.hypot(tower.getX() - getX(), tower.getY() - getY()) <= ClimbConfig.FREEZE_RADIUS) {
                tower.freeze(ClimbConfig.FREEZE_TIME);
            }
        }
    }

    /** Resists slows, freezes and stuns. */
    @Override
    public boolean isImmune(Control control) {
        return control != Control.KNOCKBACK;
    }
}
