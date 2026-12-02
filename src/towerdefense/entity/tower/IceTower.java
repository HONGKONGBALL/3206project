/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Pulses a slow effect onto all enemies within range.
 */
package towerdefense.entity.tower;

import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.effect.SlowEffect;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.fx.SpriteEffect;
import towerdefense.entity.fx.Particles;

/** A stationary Ice turret that pulses around its centre. */
public final class IceTower extends Tower {
    /** Builds a level-one Ice tower. */
    public IceTower(int col, int row, Modifier modifier) {
        super(col, row, TowerType.ICE, GameConfig.ICE_INTERVAL, modifier);
    }

    @Override
    protected void attack(List<Enemy> inRange, World world) {
        double factor = slowFactor();
        for (Enemy enemy : inRange) {
            enemy.applyEffect(new SlowEffect(factor, GameConfig.SLOW_DURATION));
            if (enemy.getCurrentSpeed() < enemy.getSpeed()) {
                world.addEffect(Particles.frost(enemy.getX(), enemy.getY(), world.getHitVariant()));
            }
        }
        world.addEffect(SpriteEffect.frost(getX(), getY(), getRange()));
    }

    private double slowFactor() {
        return getModifier().slowFactor(GameConfig.iceSlowFactor(getLevel()));
    }

    /** Returns whether the Ice turret tracks individual targets. */
    @Override
    public boolean aimsAtTargets() {
        return false;
    }

    /** Returns the percentage of speed retained by a slowed enemy. */
    @Override
    public String getStatsLine() {
        return "Slows to " + Math.round(100 * slowFactor()) + " %";
    }

    @Override
    protected double rangeAt(int level) {
        return GameConfig.iceRange(level);
    }

    @Override
    protected int upgradeCostAt(int level) {
        return GameConfig.iceUpgradeCost(level);
    }
}
