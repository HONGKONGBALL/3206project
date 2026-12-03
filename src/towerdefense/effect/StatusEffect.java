/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Tracks how long a timed enemy effect remains active.
 */
package towerdefense.effect;


/** A timed change to an enemy's movement. */
public abstract class StatusEffect {
    private final double remainingDuration;

    /** Starts the effect with the given duration in seconds. */
    protected StatusEffect(double duration) {
        remainingDuration = duration;
    }

    /** Returns the seconds remaining on this effect. */
    public double getRemainingDuration() {
        return remainingDuration;
    }

    /** Returns the multiplier applied to the enemy's walking speed. */
    public abstract double getSpeedFactor();
}
