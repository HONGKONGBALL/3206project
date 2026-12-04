/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Carries a wave's multipliers into splits and summons.
 */
package towerdefense.climb;

import java.math.BigDecimal;
import java.math.RoundingMode;
import towerdefense.climb.ClimbConfig.Form;

/** Immutable spawn statistics shared by a parent and its offspring. */
public final class WaveStats {
    private final BigDecimal regularFactor;
    private final BigDecimal hpFactor;
    private final double speedFactor;

    /** Captures the combined difficulty and omen factors for this wave. */
    public WaveStats(int floor, int wave, double hpFactor, double speedFactor) {
        BigDecimal waveGrowth = BigDecimal.valueOf(ClimbConfig.WAVE_HP).multiply(BigDecimal.valueOf(wave - 1));
        BigDecimal floorGrowth = BigDecimal.valueOf(ClimbConfig.FLOOR_HP).multiply(BigDecimal.valueOf(floor - 1));
        this.hpFactor = BigDecimal.valueOf(hpFactor);
        regularFactor = BigDecimal.ONE.add(waveGrowth).multiply(BigDecimal.ONE.add(floorGrowth)).multiply(this.hpFactor);
        this.speedFactor = speedFactor;
    }

    /** Returns the rounded health of an ordinary or boss spawn. */
    public long hp(Form form) {
        return hp(form, 1);
    }

    /** Returns the final health after multiplying every spawn factor, rounded once. */
    public long hp(Form form, int championFactor) {
        BigDecimal factor = form.isBoss() || form == Form.ENVOY ? hpFactor : regularFactor;
        return rounded(factor, form.getBaseHp() * championFactor);
    }

    /** Returns the rounded shield capacity at this wave's regular scaling. */
    public long shield() {
        return rounded(regularFactor, ClimbConfig.SHIELD_HP);
    }

    private long rounded(BigDecimal factor, int base) {
        return factor.multiply(BigDecimal.valueOf(base)).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    /** Returns the spawn speed in tiles per second. */
    public double speed(Form form) {
        return form.getSpeed() * speedFactor;
    }
}
