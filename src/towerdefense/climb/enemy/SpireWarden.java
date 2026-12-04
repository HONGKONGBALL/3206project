/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the SpireWarden climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.entity.fx.FloatingText;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.entity.enemy.Control;
import towerdefense.map.PathRoute;

/** The SpireWarden form of the climb roster. */
public final class SpireWarden extends PeriodicEnemy {
    private boolean enraged;
    private boolean wall;
    private boolean shattered;
    /** Distance before the outer gate at which the sealed Warden shatters every tower. */
    public static final double SHATTER_TILES = 2.0;
    private int escorts;
    private boolean citadel;
    private int beamTicks;

    /** Assigns the wall or escorted citadel encounter at spawn. */
    public void startEncounter(boolean wall, int escorts) {
        this.wall = wall;
        this.escorts = escorts;
        citadel = !wall;
    }

    /** Reports whether the Warden is advancing on the outer wall. */
    public boolean breaksWall() { return wall; }

    /** Reports, once, that the wall-breaking Warden has come within {@link #SHATTER_TILES} of the gate. */
    public boolean shattersTowersNow() {
        if (!wall || shattered || !isAlive()) return false;
        if (getRoute().getLength() - getDistanceTravelled() > SHATTER_TILES) return false;
        shattered = true;
        return true;
    }

    /** Reports whether damage is currently blocked. */
    public boolean sealed() { return wall || escorts > 0; }

    /** Reports whether the execution circle is firing. */
    public boolean executing() { return beamTicks > 0; }

    /** Releases one member of the escort from the seal. */
    public void envoyDeparted(World world) {
        if (--escorts == 0) world.addEffect(FloatingText.banner(
                world.getMap().cols() / 2.0, 6, "The seal is broken!"));
    }

    /** Blocks all damage during either seal and while the execution beam runs. */
    @Override
    public double takeDamage(double amount, DamageKind kind,
                             Tower source, double executeBelow) {
        return sealed() || executing() ? 0 : super.takeDamage(amount, kind, source, executeBelow);
    }

    @Override
    protected double minimumHp() { return citadel ? 1 : 0; }

    /** Holds the Warden in place for the execution beam. */
    @Override
    public void finishStep(double dt, World world) {
        if (!executing()) super.finishStep(dt, world);
    }

    /** Completes execution before the movement step or releases the normal summon. */
    @Override
    public void resolveAbility(World world) {
        if (!executing()) {
            super.resolveAbility(world);
        } else if (--beamTicks == 0) {
            citadel = false;
            world.damageEnemy(this, getExactHp(), DamageKind.TRAP, null);
        }
    }

    /** Spawns this form with its wave statistics. */
    public SpireWarden(PathRoute route, WaveStats stats) {
        super(Form.SPIRE_WARDEN, route, stats, ClimbConfig.SUMMON_INTERVAL);
    }

    /** Summons two Wraiths on its lane. */
    @Override
    protected void pulse(World world) {
        if (!wall) spawnPair(world, Form.WRAITH, childHp(Form.WRAITH), true);
    }

    /** Enters its faster phase at half health. */
    @Override
    protected void afterDamage() {
        if (citadel && getExactHp() <= getExactMaxHp() * .1) beamTicks = ClimbConfig.ticks(1);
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
