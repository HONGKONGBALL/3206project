/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Fires homing shells that deal area damage.
 */
package towerdefense.entity.tower;

import java.util.List;
import java.util.Optional;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Shell;

/** A tower that launches an explosive shell at its selected target. */
public final class CannonTower extends Tower {
    /** Builds a level-one Cannon tower. */
    public CannonTower(int col, int row, Modifier modifier) {
        super(col, row, TowerType.CANNON, GameConfig.CANNON_INTERVAL, modifier);
    }

    @Override
    protected void attack(List<Enemy> inRange, World world) {
        Optional<Enemy> selected = getTargeting().select(inRange, this);
        if (selected.isPresent()) {
            Enemy target = selected.get();
            aimAt(target);
            world.addProjectile(new Shell(getX(), getY(), target, getDamage(), GameConfig.cannonKnockback(getLevel()), this));
        }
    }

    /** Returns the damage carried by each new shell. */
    public int getDamage() {
        return getModifier().towerDamage(getType(), GameConfig.cannonDamage(getLevel()));
    }

    /** Returns the damage per hit at the current level. */
    @Override
    public String getStatsLine() {
        return "Damage " + getDamage();
    }

    @Override
    protected double rangeAt(int level) {
        return GameConfig.cannonRange(level);
    }

    @Override
    protected int upgradeCostAt(int level) {
        return GameConfig.cannonUpgradeCost(level);
    }
}
