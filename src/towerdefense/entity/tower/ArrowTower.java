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
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.projectile.Arrow;

/** A single-target tower that fires arrows. */
public final class ArrowTower extends Tower {
    /** Builds a level-one Arrow tower at the given tile. */
    public ArrowTower(int col, int row) {
        super(col, row, TowerType.ARROW.getRange(), GameConfig.ARROW_INTERVAL,
                TowerType.ARROW.getTurretSprite());
    }

    /** Aims and launches an arrow at the selected target. */
    @Override
    protected void attack(List<Enemy> inRange, World world) {
        Optional<Enemy> selected = getTargetingStrategy().select(inRange, this);
        if (selected.isPresent()) {
            Enemy target = selected.get();
            aimAt(target);
            world.addProjectile(new Arrow(getX(), getY(), target, GameConfig.ARROW_DAMAGE));
        }
    }
}
