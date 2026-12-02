/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the Blobling climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.map.PathRoute;

/** The Blobling form of the climb roster. */
public final class Blobling extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public Blobling(PathRoute route, WaveStats stats) {
        super(Form.BLOBLING, route, stats);
        setSpawnHp((double) stats.hp(Form.MAGMA_BLOB) / ClimbConfig.BLOBLING_HP_DIVISOR);
    }

    /** Draws the parent sprite at Blobling scale. */
    @Override
    protected double spriteScale() {
        return super.spriteScale() * ClimbConfig.BLOBLING_SCALE;
    }
}
