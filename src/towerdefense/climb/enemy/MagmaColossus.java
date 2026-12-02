/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the MagmaColossus climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.map.PathRoute;

/** The MagmaColossus form of the climb roster. */
public final class MagmaColossus extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public MagmaColossus(PathRoute route, WaveStats stats) {
        super(Form.MAGMA_COLOSSUS, route, stats);
    }

    /** Returns the Colossus armor. */
    @Override
    protected double armor() {
        return ClimbConfig.BOSS_ARMOR;
    }

    /** Splits into two triple-health Blobs. */
    @Override
    public void onDeath(World world) {
        spawnPair(world, Form.MAGMA_BLOB, childHp(Form.MAGMA_BLOB) * ClimbConfig.TRIPLE_HP, false);
    }
}
