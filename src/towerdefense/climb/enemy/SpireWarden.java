/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the SpireWarden climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.entity.enemy.Control;
import towerdefense.map.PathRoute;

/** The SpireWarden form of the climb roster. */
public final class SpireWarden extends PeriodicEnemy {
    private boolean enraged;

    /** Spawns this form with its wave statistics. */
    public SpireWarden(PathRoute route, WaveStats stats) {
        super(Form.SPIRE_WARDEN, route, stats, ClimbConfig.SUMMON_INTERVAL);
    }

    /** Summons two Wraiths on its lane. */
    @Override
    protected void pulse(World world) {
        spawnPair(world, Form.WRAITH, childHp(Form.WRAITH), true);
    }

    /** Enters its faster phase at half health. */
    @Override
    protected void afterDamage() {
        if (!enraged && getExactHp() <= getExactMaxHp() * ClimbConfig.WARDEN_THRESHOLD) {
            enraged = true;
            clearMovementEffects();
        }
    }

    /** Returns the armor of the current phase. */
    @Override
    protected double armor() {
        return enraged ? 0 : ClimbConfig.BOSS_ARMOR;
    }

    /** Returns the walking speed of the current phase. */
    @Override
    public double getSpeed() {
        return super.getSpeed() * (enraged ? ClimbConfig.WARDEN_SPEED : 1);
    }

    /** Reports second-phase immunity. */
    @Override
    public boolean isImmune(Control control) {
        return enraged && control != Control.KNOCKBACK;
    }

    /** Signals a run loss on escape. */
    @Override
    public boolean endsRunAtGate() {
        return true;
    }
}
