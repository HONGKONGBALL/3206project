/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Extends the radius of shell explosions.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;

/** Extends the radius of shell explosions. */
public final class BlastRelic extends Relic {
    private final double bonus;

    /** Creates the relic with its card details and effect. */
    public BlastRelic(String title, String description, Sprite icon,
                      double bonus) {
        super(title, description, icon);
        this.bonus = bonus;
    }

    /** Returns the extended shell blast radius. */
    @Override
    public double blastRadius(double radius) {
        return radius + bonus;
    }
}
