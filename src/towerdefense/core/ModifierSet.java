/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Applies rule adjustments in their supplied order.
 */
package towerdefense.core;

import java.util.List;
import java.math.BigDecimal;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;

/** Combines modifiers by passing each result to the next modifier. */
public final class ModifierSet extends ClimbModifierChain {
    /** Copies the modifiers in application order. */
    public ModifierSet(List<? extends Modifier> parts) {
        super(parts);
    }

    /** Returns the tower damage under these rules. */
    @Override
    public int towerDamage(TowerType type, int damage) {
        for (Modifier part : parts()) {
            damage = part.towerDamage(type, damage);
        }
        return damage;
    }

    /** Returns the tower range under these rules. */
    @Override
    public double towerRange(TowerType type, double range) {
        for (Modifier part : parts()) {
            range = part.towerRange(type, range);
        }
        return range;
    }

    /** Returns the time between attacks under these rules. */
    @Override
    public double towerInterval(TowerType type, double interval) {
        for (Modifier part : parts()) {
            interval = part.towerInterval(type, interval);
        }
        return interval;
    }

    /** Returns the speed factor of an Ice pulse under these rules. */
    @Override
    public double slowFactor(double factor) {
        for (Modifier part : parts()) {
            factor = part.slowFactor(factor);
        }
        return factor;
    }

    /** Returns the shell blast radius under these rules. */
    @Override
    public double blastRadius(double radius) {
        for (Modifier part : parts()) {
            radius = part.blastRadius(radius);
        }
        return radius;
    }

    /** Returns the tower build price under these rules. */
    @Override
    public int buildCost(TowerType type, int cost) {
        for (Modifier part : parts()) {
            cost = part.buildCost(type, cost);
        }
        return cost;
    }

    /** Returns the tower upgrade price under these rules. */
    @Override
    public int upgradeCost(TowerType type, int cost) {
        for (Modifier part : parts()) {
            cost = part.upgradeCost(type, cost);
        }
        return cost;
    }

    /** Returns the percentage refunded on sale under these rules. */
    @Override
    public int sellPercent(int percent) {
        for (Modifier part : parts()) {
            percent = part.sellPercent(percent);
        }
        return percent;
    }

    /** Returns the gold for defeating an enemy under these rules. */
    @Override
    public int killReward(int reward) {
        for (Modifier part : parts()) {
            reward = part.killReward(reward);
        }
        return reward;
    }

    /** Returns the gold for clearing a wave under these rules. */
    @Override
    public int waveBonus(int bonus, int goldBeforeBonus) {
        for (Modifier part : parts()) {
            bonus = part.waveBonus(bonus, goldBeforeBonus);
        }
        return bonus;
    }

    /** Returns the highest execution threshold enabled for this enemy. */
    @Override
    public double executionThreshold(Enemy enemy) {
        double threshold = 0;
        for (Modifier part : parts()) {
            threshold = Math.max(threshold, part.executionThreshold(enemy));
        }
        return threshold;
    }

    /** Returns the enemy maximum health multiplier under these rules. */
    @Override
    public double enemyHp(double factor) {
        BigDecimal product = BigDecimal.valueOf(factor);
        for (Modifier part : parts()) {
            product = product.multiply(BigDecimal.valueOf(part.enemyHp(1)));
        }
        return product.doubleValue();
    }

    /** Returns the enemy movement speed multiplier under these rules. */
    @Override
    public double enemySpeed(double factor) {
        for (Modifier part : parts()) {
            factor = part.enemySpeed(factor);
        }
        return factor;
    }
}
