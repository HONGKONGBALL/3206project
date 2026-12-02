/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Multiplies enemy speed for a limited duration.
 */
package towerdefense.effect;

/** A temporary speed reduction from an Ice tower. */
public final class SlowEffect extends StatusEffect {
    private final double factor;

    /** Applies the speed factor for the given duration in seconds. */
    public SlowEffect(double factor, double duration) {
        super(duration);
        this.factor = factor;
    }

    /** Returns the fraction of normal speed retained during the slow. */
    @Override
    public double getSpeedFactor() {
        return factor;
    }
}
