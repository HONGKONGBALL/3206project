/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the Shaman climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.PathRoute;

/** The Shaman form of the climb roster. */
public final class Shaman extends PeriodicEnemy {
    /** Spawns this form with its wave statistics. */
    public Shaman(PathRoute route, WaveStats stats) {
        super(Form.SHAMAN, route, stats, ClimbConfig.HEAL_INTERVAL);
    }

    /** Heals nearby allies at each pulse. */
    @Override
    protected void pulse(World world) {
        for (Enemy ally : world.getEnemies()) {
            if (ally != this && ally.isAlive()
                    && Math.hypot(ally.getX() - getX(), ally.getY() - getY()) <= ClimbConfig.HEAL_RADIUS) {
                ally.heal(ally.getExactMaxHp() * ClimbConfig.HEAL_SHARE);
            }
        }
    }
}
