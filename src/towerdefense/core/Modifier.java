/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the neutral tower, enemy and economy rules.
 */
package towerdefense.core;

import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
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

    /** Returns the continuous vulnerability supplied by a slowing aura. */
    public double vulnerability(double fraction) { return fraction; }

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

    /** Returns the immediate life gain on acquisition. */
    public int acquisitionLives(int lives) {
        return lives;
    }

    /** Returns the life gain after a cleared floor. */
    public int floorLives(int lives) {
        return lives;
    }

    /** Returns the life gain on a later boss kill. */
    public int bossKillHealing(int heal) {
        return heal;
    }

    /** Returns the life cost of an ordinary escape. */
    public int escapeCost(int cost) {
        return cost;
    }

    /** Returns the remaining lives after an ordinary escape. */
    public int rescueLives(int lives) {
        return lives;
    }

    /** Returns the number of doors to deal. */
    public int doorCount(int count) {
        return count;
    }

    /** Returns the shard multiplier at settlement. */
    public double shardFactor(double factor) {
        return factor;
    }

    /** Returns the duration of a projected slow in ticks. */
    public int auraSlowTicks(int ticks) {
        return ticks;
    }

    /** Adjusts the first successful tower purchase on this floor. */
    public int firstBuildCost(int cost) {
        return cost;
    }

    /** Returns the price of a mastery. */
    public int masteryCost(int cost) {
        return cost;
    }

    /** Returns the fee for a climb fusion. */
    public int fusionCost(int cost) {
        return cost;
    }

    /** Adjusts the gold earned for a qualifying early call. */
    public int earlyCallBonus(int bonus) {
        return bonus;
    }

    /** Returns the number of victims a limited bolt can pierce. */
    public int boltPierce(int count) {
        return count;
    }

    /** Returns the number of additional lightning targets. */
    public int lightningJumps(int count) {
        return count;
    }

    /** Returns the full duration of an applied dose. */
    public double poisonDuration(double seconds) {
        return seconds;
    }

    /** Returns the duration of a timed movement impairment. */
    public double controlDuration(double seconds) {
        return seconds;
    }

    /** Returns the speed bonus projected by a banner. */
    public double bannerBonus(double bonus) {
        return bonus;
    }

    /** Returns the radius of a projected aura. */
    public double auraRadius(TowerType type, double radius) {
        return radius;
    }

    /** Resolves outgoing damage using the firing tower and current board. */
    public double outgoingDamage(Tower source, World world, double amount) {
        return amount;
    }

    /** Adds attack speed contributions for this tower on the current board. */
    public double attackSpeedBonus(Tower source, World world, double bonus) {
        return bonus;
    }

    /** Adjusts the first direct tower hit on a victim. */
    public double firstHitDamage(double amount) {
        return amount;
    }

    /** Resolves a queued death effect with the deceased enemy's final position and credit. */
    public void deathEffect(Enemy enemy, World world) {
    }
}
