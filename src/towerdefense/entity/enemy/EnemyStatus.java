/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Tracks simultaneous timed effects and poison ownership.
 */
package towerdefense.entity.enemy;

import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.effect.StatusEffect;
import towerdefense.entity.tower.Tower;

/** Timers attached to one enemy. */
public final class EnemyStatus {
    private final List<TimedFactor> slows = new ArrayList<>();
    private final List<TimedFactor> vulnerabilities = new ArrayList<>();
    private StatusEffect campaignSlow;
    private final Enemy owner;
    private int age;
    private double exposureThisTick;
    private int stoppedUntil;
    private int poisonUntil;
    private double poisonRate;
    private boolean corrosive;
    private Tower poisonSource;
    private boolean plague;
    private double doseDuration;
    private boolean firstHit = true;

    EnemyStatus(Enemy owner) {
        this.owner = owner;
    }

    /** Applies extra damage taken for the specified interval. */
    public void expose(double bonus, double seconds) {
        if (owner.isTargetable()) {
            if (seconds == GameConfig.STEP) exposureThisTick = Math.max(exposureThisTick, bonus);
            else vulnerabilities.add(new TimedFactor(bonus, expiry(seconds)));
        }
    }

    double vulnerability() {
        double strongest = exposureThisTick;
        for (TimedFactor effect : vulnerabilities) {
            strongest = Math.max(strongest, effect.factor);
        }
        return strongest;
    }

    /** Applies a stronger dose or transfers ownership on an equal-strength refresh. */
    public void poison(double dps, double seconds, boolean corrosion, Tower source) {
        poison(dps, seconds, corrosion, source, false);
    }

    /** Records dose strength, lifetime, mastery and the tower credited for its damage. */
    public void poison(double dps, double seconds, boolean corrosion, Tower source, boolean spreads) {
        if (!owner.isTargetable() || (poisonUntil > age && dps < poisonRate)) {
            return;
        }
        poisonUntil = expiry(seconds);
        poisonRate = dps;
        corrosive = corrosion;
        poisonSource = source;
        doseDuration = seconds;
        plague = spreads;
    }

    /** Relays an active Plague dose from a dying enemy with its full original duration. */
    public void spreadPoison(World world) {
        if (plague && poisonUntil > age) {
            for (Enemy enemy : world.getEnemies()) {
                if (enemy.isTargetable() && Math.hypot(enemy.getX() - owner.getX(), enemy.getY() - owner.getY())
                        <= ClimbConfig.PLAGUE_RADIUS) {
                    enemy.getStatus().poison(poisonRate, doseDuration, corrosive, poisonSource, true);
                }
            }
        }
    }

    /** Consumes the first tower-hit flag and reports its previous value. */
    public boolean consumeFirstHit() {
        boolean result = firstHit;
        firstHit = false;
        return result;
    }

    /** Returns the stored outgoing strength for refresh eligibility. */
    public double getPoisonRate() { return age < poisonUntil ? poisonRate : 0; }

    /** Returns the time left on the active poison. */
    public double getPoisonLeft() {
        return Math.max(0, poisonUntil - age) * GameConfig.STEP;
    }

    /** Returns whether the active dose suppresses armor and shield refill. */
    public boolean isCorroded() {
        return corrosive && poisonUntil > age;
    }

    void applyPoison(World world) {
        if (poisonUntil > age && owner.isTargetable()) {
            world.damageEnemy(owner, poisonRate * GameConfig.STEP, DamageKind.POISON, poisonSource);
        }
    }

    /** Applies a projected slow until its last active or lingering tick expires. */
    public void projectSlow(double factor, int ticks) {
        if (!owner.isTargetable() || owner.isImmune(Control.SLOW)) {
            return;
        }
        int expiry = age + ticks;
        for (TimedFactor slow : slows) {
            if (slow.factor == factor) {
                slow.until = Math.max(slow.until, expiry);
                return;
            }
        }
        slows.add(new TimedFactor(factor, expiry));
    }

    void slow(StatusEffect effect, boolean campaign) {
        if (!campaign) {
            slows.add(new TimedFactor(effect.getSpeedFactor(), expiry(effect.getRemainingDuration())));
        } else if (campaignSlow != null && campaignSlow.getSpeedFactor() < effect.getSpeedFactor()) {
            campaignSlow.refreshDuration(effect.getRemainingDuration());
        } else {
            campaignSlow = effect;
        }
    }

    void tickCampaignSlow(double dt) {
        if (campaignSlow != null) {
            campaignSlow.tick(dt);
            if (campaignSlow.isExpired()) {
                campaignSlow = null;
            }
        }
    }

    void stop(double seconds) {
        stoppedUntil = Math.max(stoppedUntil, expiry(seconds));
    }

    void clearMovement() {
        stoppedUntil = age;
        campaignSlow = null;
        slows.clear();
    }

    double speedFactor() {
        if (age < stoppedUntil) {
            return 0;
        }
        double factor = campaignSlow == null ? 1 : campaignSlow.getSpeedFactor();
        for (TimedFactor slow : slows) {
            factor = Math.min(factor, slow.factor);
        }
        return factor;
    }

    void advance() {
        age++;
        exposureThisTick = 0;
        slows.removeIf(s -> s.until <= age);
        vulnerabilities.removeIf(v -> v.until <= age);
        if (age == poisonUntil) {
            poisonSource = null;
            poisonRate = 0;
            corrosive = false;
        }
    }

    int age() {
        return age;
    }

    private int expiry(double seconds) {
        return age + ClimbConfig.ticks(seconds);
    }

    private static final class TimedFactor {
        private final double factor;
        private int until;

        private TimedFactor(double factor, int until) {
            this.factor = factor;
            this.until = until;
        }
    }
}
