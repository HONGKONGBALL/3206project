/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: A high-health enemy that costs five lives at the base.
 */
package towerdefense.entity.enemy;

import towerdefense.core.GameConfig;
import towerdefense.map.PathRoute;

/** A high-health enemy that costs five lives at the base. */
public final class Boss extends Enemy {
    /** Spawns a Boss with the given wave's hit points. */
    public Boss(PathRoute route, int wave) {
        super(route, wave, GameConfig.BOSS_BASE_HP, GameConfig.BOSS_SPEED,
                GameConfig.BOSS_REWARD, GameConfig.BOSS_LIVES_COST, EnemyType.BOSS.getSprite());
    }

    /** Identifies the campaign boss. */
    @Override
    public boolean isBoss() {
        return true;
    }

    /** Resists the campaign slow and knockback effects. */
    @Override
    public boolean isImmune(Control control) {
        return control == Control.SLOW || control == Control.KNOCKBACK;
    }
}
