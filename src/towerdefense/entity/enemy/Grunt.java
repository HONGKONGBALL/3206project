/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Supplies the Grunt's configured statistics and sprite.
 */
package towerdefense.entity.enemy;

import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** A basic enemy that follows the route at the configured Grunt speed. */
public final class Grunt extends Enemy {
    /** Spawns a Grunt at the start of the route with the given wave's HP. */
    public Grunt(PathRoute route, int wave) {
        super(route, wave, GameConfig.GRUNT_BASE_HP, GameConfig.GRUNT_SPEED,
                GameConfig.GRUNT_REWARD, GameConfig.GRUNT_LIVES_COST, Sprite.ENEMY_GRUNT);
    }

    /** Keeps this side-view sprite upright along the path. */
    @Override
    protected boolean turnsWithPath() {
        return false;
    }
}
