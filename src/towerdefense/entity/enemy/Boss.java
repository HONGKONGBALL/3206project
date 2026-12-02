/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: A high-health enemy that costs five lives at the base.
 */
package towerdefense.entity.enemy;

import towerdefense.core.GameConfig;
import towerdefense.effect.StatusEffect;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** A high-health enemy that costs five lives at the base. */
public final class Boss extends Enemy {
    /** Spawns a Boss with the given wave's hit points. */
    public Boss(PathRoute route, int wave) {
        super(route, wave, GameConfig.BOSS_BASE_HP, GameConfig.BOSS_SPEED,
                GameConfig.BOSS_REWARD, GameConfig.BOSS_LIVES_COST, Sprite.ENEMY_BOSS);
    }

    /** Keeps the Boss moving at full speed through an Ice pulse. */
    @Override
    public void applyEffect(StatusEffect incoming) {
    }

    /** Keeps its position when hit by a shockwave. */
    @Override
    public void knockBack(double tiles) {
    }
}
