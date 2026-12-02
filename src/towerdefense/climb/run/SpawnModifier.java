/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Applies spawn health and speed factors.
 */
package towerdefense.climb.run;

import towerdefense.core.Modifier;

/** Adjusts spawned enemies for a floor difficulty or omen. */
final class SpawnModifier extends Modifier {
    private final double hp;
    private final double speed;

    SpawnModifier(double hp, double speed) {
        this.hp = hp;
        this.speed = speed;
    }

    /** Returns the product of spawn health factors. */
    @Override
    public double enemyHp(double factor) { return factor * hp; }

    /** Returns the product of spawn speed factors. */
    @Override
    public double enemySpeed(double factor) { return factor * speed; }
}
