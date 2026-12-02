/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: A fast enemy with low hit points.
 */
package towerdefense.entity.enemy;

import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** A fast enemy with low hit points. */
public final class Runner extends Enemy {
    /** Spawns a Runner with the given wave's hit points. */
    public Runner(PathRoute route, int wave) {
        super(route, wave, GameConfig.RUNNER_BASE_HP, GameConfig.RUNNER_SPEED,
                GameConfig.RUNNER_REWARD, GameConfig.RUNNER_LIVES_COST, Sprite.ENEMY_RUNNER);
    }

    /** Keeps this side-view sprite upright along the path. */
    @Override
    protected boolean turnsWithPath() {
        return false;
    }
}
