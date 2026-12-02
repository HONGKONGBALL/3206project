/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Tracks how long a timed enemy effect remains active.
 */
package towerdefense.effect;

import towerdefense.core.GameConfig;

/** A timed change to an enemy's movement. */
public abstract class StatusEffect {
    private double remainingDuration;

    /** Starts the effect with the given duration in seconds. */
    protected StatusEffect(double duration) {
        remainingDuration = duration;
    }

    /** Advances the timer by one simulation step. */
    public void tick(double dt) {
        remainingDuration -= dt;
    }

    /** Returns whether the timer has finished. */
    public boolean isExpired() {
        return remainingDuration <= GameConfig.TIME_EPSILON;
    }

    /** Returns the seconds remaining on this effect. */
    public double getRemainingDuration() {
        return remainingDuration;
    }

    /** Restarts the timer with the duration supplied by a fresh effect. */
    public void refreshDuration(double duration) {
        remainingDuration = duration;
    }

    /** Returns the multiplier applied to the enemy's walking speed. */
    public abstract double getSpeedFactor();
}
