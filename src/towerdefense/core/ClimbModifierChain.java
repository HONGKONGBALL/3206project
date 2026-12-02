/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Composes climb combat and transaction modifiers in acquisition order.
 */
package towerdefense.core;

import java.util.List;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

/** The climb-specific part of an ordered modifier set. */
abstract class ClimbModifierChain extends Modifier {
    private final List<Modifier> parts;

    ClimbModifierChain(List<? extends Modifier> parts) {
        this.parts = List.copyOf(parts);
    }

    List<Modifier> parts() {
        return parts;
    }

    /** Adjusts the first successful tower purchase on this floor. */
    @Override
    public int firstBuildCost(int cost) {
        for (Modifier part : parts) {
            cost = part.firstBuildCost(cost);
        }
        return cost;
    }

    /** Returns the price of a mastery. */
    @Override
    public int masteryCost(int cost) {
        for (Modifier part : parts) {
            cost = part.masteryCost(cost);
        }
        return cost;
    }

    /** Returns the fee for a climb fusion. */
    @Override
    public int fusionCost(int cost) {
        for (Modifier part : parts) {
            cost = part.fusionCost(cost);
        }
        return cost;
    }

    /** Adjusts the gold earned for a qualifying early call. */
    @Override
    public int earlyCallBonus(int bonus) {
        for (Modifier part : parts) {
            bonus = part.earlyCallBonus(bonus);
        }
        return bonus;
    }

    /** Returns the number of victims a limited bolt can pierce. */
    @Override
    public int boltPierce(int count) {
        for (Modifier part : parts) {
            count = part.boltPierce(count);
        }
        return count;
    }

    /** Returns the number of additional lightning targets. */
    @Override
    public int lightningJumps(int count) {
        for (Modifier part : parts) {
            count = part.lightningJumps(count);
        }
        return count;
    }

    /** Returns the full duration of an applied dose. */
    @Override
    public double poisonDuration(double seconds) {
        for (Modifier part : parts) {
            seconds = part.poisonDuration(seconds);
        }
        return seconds;
    }

    /** Returns the duration of a timed movement impairment. */
    @Override
    public double controlDuration(double seconds) {
        for (Modifier part : parts) {
            seconds = part.controlDuration(seconds);
        }
        return seconds;
    }

    /** Returns the speed bonus projected by a banner. */
    @Override
    public double bannerBonus(double bonus) {
        for (Modifier part : parts) {
            bonus = part.bannerBonus(bonus);
        }
        return bonus;
    }

    /** Returns the radius of a projected aura. */
    @Override
    public double auraRadius(TowerType type, double radius) {
        for (Modifier part : parts) {
            radius = part.auraRadius(type, radius);
        }
        return radius;
    }

    /** Resolves outgoing damage using the firing tower and current board. */
    @Override
    public double outgoingDamage(Tower source, World world, double amount) {
        for (Modifier part : parts) {
            amount = part.outgoingDamage(source, world, amount);
        }
        return amount;
    }

    /** Adds attack speed contributions for this tower on the current board. */
    @Override
    public double attackSpeedBonus(Tower source, World world, double bonus) {
        for (Modifier part : parts) {
            bonus = part.attackSpeedBonus(source, world, bonus);
        }
        return bonus;
    }

    /** Adjusts the first direct tower hit on a victim. */
    @Override
    public double firstHitDamage(double amount) {
        for (Modifier part : parts) {
            amount = part.firstHitDamage(amount);
        }
        return amount;
    }

    /** Runs each owned death effect in acquisition order. */
    @Override
    public void deathEffect(Enemy enemy, World world) {
        for (Modifier part : parts) {
            part.deathEffect(enemy, world);
        }
    }
}
