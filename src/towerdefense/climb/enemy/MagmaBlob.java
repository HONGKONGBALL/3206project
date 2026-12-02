/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the MagmaBlob climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.map.PathRoute;

/** The MagmaBlob form of the climb roster. */
public final class MagmaBlob extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public MagmaBlob(PathRoute route, WaveStats stats) {
        super(Form.MAGMA_BLOB, route, stats);
    }

    /** Splits into Bloblings at its current position. */
    @Override
    public void onDeath(World world) {
        spawnPair(world, Form.BLOBLING, getExactMaxHp() / ClimbConfig.BLOBLING_HP_DIVISOR, false);
    }
}
