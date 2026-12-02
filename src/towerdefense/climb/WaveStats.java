/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Carries a wave's multipliers into splits and summons.
 */
package towerdefense.climb;

import towerdefense.climb.ClimbConfig.Form;

/** Immutable spawn statistics shared by a parent and its offspring. */
public final class WaveStats {
    private final double waveFactor;
    private final double floorFactor;
    private final double hpFactor;
    private final double speedFactor;

    /** Captures the combined difficulty and omen factors for this wave. */
    public WaveStats(int floor, int wave, double hpFactor, double speedFactor) {
        waveFactor = 1 + ClimbConfig.WAVE_HP * (wave - 1);
        floorFactor = 1 + ClimbConfig.FLOOR_HP * (floor - 1);
        this.hpFactor = hpFactor;
        this.speedFactor = speedFactor;
    }

    /** Returns the rounded health of an ordinary or boss spawn. */
    public long hp(Form form) {
        return form.isBoss() ? Math.round(form.getBaseHp() * hpFactor) : regularHp(form.getBaseHp());
    }

    /** Returns the rounded shield capacity at this wave's regular scaling. */
    public long shield() {
        return regularHp(ClimbConfig.SHIELD_HP);
    }

    private long regularHp(int base) {
        return Math.round(base * waveFactor * floorFactor * hpFactor);
    }

    /** Returns the spawn speed in tiles per second. */
    public double speed(Form form) {
        return form.getSpeed() * speedFactor;
    }
}
