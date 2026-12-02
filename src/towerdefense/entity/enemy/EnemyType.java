/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Links the enemy names in wave files to their constructors.
 */
package towerdefense.entity.enemy;

import java.util.function.BiFunction;
import towerdefense.map.PathRoute;

/** Enemy types accepted in a wave file. */
public enum EnemyType {
    GRUNT(Grunt::new), RUNNER(Runner::new), TANK(Tank::new), BOSS(Boss::new);

    private final BiFunction<PathRoute, Integer, Enemy> constructor;

    EnemyType(BiFunction<PathRoute, Integer, Enemy> constructor) {
        this.constructor = constructor;
    }

    Enemy create(PathRoute route, int wave) {
        return constructor.apply(route, wave);
    }
}
