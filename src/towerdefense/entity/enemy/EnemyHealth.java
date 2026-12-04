/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Resolves armor, vulnerability, shield absorption and fractional health.
 */
package towerdefense.entity.enemy;

import towerdefense.climb.ClimbConfig;

/** The health and shield pools of one enemy. */
final class EnemyHealth {
    private static final double ZERO_RESIDUE = 1e-9;
    private double hp;
    private double maximum;
    private double shield;
    private double capacity;
    private int refillTick;

    void reset(double value) {
        hp = value;
        maximum = value;
    }

    void shield(double value) {
        shield = value;
        capacity = value;
    }

    void refill(int tick, boolean corroded) {
        if (!corroded && tick >= refillTick) {
            shield = capacity;
        }
    }

    double hit(double amount, DamageKind kind, EnemyStatus status, double executeBelow, double minimumHp) {
        if (kind != DamageKind.TRAP) amount *= 1 + status.vulnerability();
        if (kind != DamageKind.POISON && kind != DamageKind.TRAP && capacity > 0) {
            double absorbed = Math.min(shield, amount);
            shield -= absorbed;
            amount -= absorbed;
            refillTick = status.age() + ClimbConfig.ticks(ClimbConfig.REFILL_DELAY);
        }
        double before = hp;
        hp = Math.max(0, hp - amount);
        if (shield <= ZERO_RESIDUE) shield = 0;
        if (hp <= ZERO_RESIDUE) hp = 0;
        if (hp < maximum * executeBelow) {
            hp = 0;
        }
        hp = Math.max(minimumHp, hp);
        return before - hp;
    }

    void heal(double amount) {
        hp = Math.min(maximum, hp + amount);
    }

    double hp() {
        return hp;
    }

    double maximum() {
        return maximum;
    }

    double shield() {
        return shield;
    }

    double capacity() {
        return capacity;
    }
}
