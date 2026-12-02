/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Fires a homing arrow at the selected enemy.
 */
package towerdefense.entity.tower;

import java.util.List;
import java.util.Optional;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Arrow;
import towerdefense.entity.fx.Burst;

/** A single-target tower that fires arrows. */
public final class ArrowTower extends Tower {
    /** Builds a level-one Arrow tower at the given tile. */
    public ArrowTower(int col, int row, Modifier modifier) {
        super(col, row, TowerType.ARROW, GameConfig.ARROW_INTERVAL, modifier);
    }

    /** Aims and launches an arrow at the selected target. */
    @Override
    protected void attack(List<Enemy> inRange, World world) {
        Optional<Enemy> selected = getTargeting().select(inRange, this);
        if (selected.isPresent()) {
            Enemy target = selected.get();
            double angle = aimAt(target);
            double tipX = getX() + GameConfig.MUZZLE_OFFSET * Math.cos(angle);
            double tipY = getY() + GameConfig.MUZZLE_OFFSET * Math.sin(angle);
            world.addEffect(Burst.muzzle(tipX, tipY));
            world.addProjectile(new Arrow(getX(), getY(), target, getDamage(), this));
        }
    }

    /** Returns the damage carried by each new arrow. */
    public int getDamage() {
        return getModifier().towerDamage(getType(), GameConfig.arrowDamage(getLevel()));
    }

    /** Returns the damage per hit at the current level. */
    @Override
    public String getStatsLine() {
        return "Damage " + getDamage();
    }

    @Override
    protected double rangeAt(int level) {
        return GameConfig.arrowRange(level);
    }

    @Override
    protected int upgradeCostAt(int level) {
        return GameConfig.arrowUpgradeCost(level);
    }
}
