/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Tracks the simulation lifetime of a visual effect.
 */
package towerdefense.entity.fx;

import towerdefense.core.World;
import towerdefense.entity.GameObject;

/** A temporary drawing anchored at a position on the map. */
public abstract class VisualEffect extends GameObject {
    private final double duration;
    private double age;

    /** Starts an effect at the given tile coordinates for a duration in seconds. */
    protected VisualEffect(double x, double y, double duration) {
        super(x, y);
        this.duration = duration;
    }

    /** Advances the effect by one simulation step. */
    @Override
    public final void update(double dt, World world) {
        age += dt;
        if (age >= duration) {
            markDead();
        }
    }

    /** Ends a wave-bound effect at the combat boundary. */
    public void waveCleared() {
    }

    /** Returns the fraction of the effect's lifetime that has elapsed. */
    protected double progress() {
        return age / duration;
    }
}
