/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Creates enemies for a particular route.
 */
package towerdefense.entity.enemy;

import towerdefense.core.Modifier;
import towerdefense.map.PathRoute;

/** Creates each requested enemy at the spawn of this level. */
public final class EnemyFactory {
    private final PathRoute route;
    private final Modifier modifier;
    private final int levelOffset;

    /** Selects the route for all enemies made by this factory. */
    public EnemyFactory(PathRoute route) {
        this(route, Modifier.NONE, 0);
    }

    /** Selects the route, rules and wave level offset for new enemies. */
    public EnemyFactory(PathRoute route, Modifier modifier, int levelOffset) {
        this.route = route;
        this.modifier = modifier;
        this.levelOffset = levelOffset;
    }

    /** Creates the specified type with the wave's scaled hit points. */
    public Enemy create(EnemyType type, int wave) {
        Enemy enemy = type.create(route, wave + levelOffset);
        enemy.scale(modifier.enemyHp(1.0), modifier.enemySpeed(1.0));
        return enemy;
    }
}
