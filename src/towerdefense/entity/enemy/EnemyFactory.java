/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Creates enemies for a particular route.
 */
package towerdefense.entity.enemy;

import towerdefense.map.PathRoute;

/** Creates each requested enemy at the spawn of this level. */
public final class EnemyFactory {
    private final PathRoute route;

    /** Selects the route for all enemies made by this factory. */
    public EnemyFactory(PathRoute route) {
        this.route = route;
    }

    /** Creates the specified type with the wave's scaled hit points. */
    public Enemy create(EnemyType type, int wave) {
        return type.create(route, wave);
    }
}
