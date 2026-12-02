/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the neutral tower, enemy and economy rules.
 */
package towerdefense.core;

import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;

/** Supplies rule adjustments for one game. */
public class Modifier {
    public static final Modifier NONE = new Modifier();

    /** Returns the tower damage under these rules. */
    public int towerDamage(TowerType type, int damage) {
        return damage;
    }

    /** Returns the tower range under these rules. */
    public double towerRange(TowerType type, double range) {
        return range;
    }

    /** Returns the time between attacks under these rules. */
    public double towerInterval(TowerType type, double interval) {
        return interval;
    }

    /** Returns the speed factor of an Ice pulse under these rules. */
    public double slowFactor(double factor) {
        return factor;
    }

    /** Returns the shell blast radius under these rules. */
    public double blastRadius(double radius) {
        return radius;
    }

    /** Returns the tower build price under these rules. */
    public int buildCost(TowerType type, int cost) {
        return cost;
    }

    /** Returns the tower upgrade price under these rules. */
    public int upgradeCost(TowerType type, int cost) {
        return cost;
    }

    /** Returns the percentage refunded on sale under these rules. */
    public int sellPercent(int percent) {
        return percent;
    }

    /** Returns the gold for defeating an enemy under these rules. */
    public int killReward(int reward) {
        return reward;
    }

    /** Returns the gold for clearing a wave under these rules. */
    public int waveBonus(int bonus, int goldBeforeBonus) {
        return bonus;
    }

    /** Returns the health fraction below which a damaged enemy is executed. */
    public double executionThreshold(Enemy enemy) {
        return 0;
    }

    /** Returns the enemy maximum health multiplier under these rules. */
    public double enemyHp(double factor) {
        return factor;
    }

    /** Returns the enemy movement speed multiplier under these rules. */
    public double enemySpeed(double factor) {
        return factor;
    }
}
