/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: An armored enemy that reduces damage from each hit.
 */
package towerdefense.entity.enemy;

import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** An armored enemy that reduces damage from each hit. */
public final class Tank extends Enemy {
    /** Spawns a Tank with the given wave's hit points. */
    public Tank(PathRoute route, int wave) {
        super(route, wave, GameConfig.TANK_BASE_HP, GameConfig.TANK_SPEED,
                GameConfig.TANK_REWARD, GameConfig.TANK_LIVES_COST, Sprite.ENEMY_TANK);
    }

    /** Applies armor to each hit before subtracting hit points. */
    @Override
    public int takeDamage(int amount) {
        return super.takeDamage(Math.max(GameConfig.MIN_ARMORED_DAMAGE, amount - GameConfig.TANK_ARMOR));
    }

    /** Reduces the distance pushed by a shockwave. */
    @Override
    public void knockBack(double tiles) {
        super.knockBack(tiles * GameConfig.TANK_KNOCKBACK_FACTOR);
    }
}
