/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Creates enemies for a particular route.
 */
package towerdefense.entity.enemy;

import java.util.List;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.map.PathRoute;

/** Creates each requested enemy at the spawn of this level. */
public final class EnemyFactory {
    private final List<PathRoute> lanes;
    private final Modifier modifier;
    private final int levelOffset;

    /** Selects the route for all enemies made by this factory. */
    public EnemyFactory(PathRoute route) {
        this(route, Modifier.NONE, 0);
    }

    /** Selects the route, rules and wave level offset for new enemies. */
    public EnemyFactory(PathRoute route, Modifier modifier, int levelOffset) {
        this(List.of(route), modifier, levelOffset);
    }

    /** Selects the lanes and spawn multipliers for a floor. */
    public EnemyFactory(List<PathRoute> lanes, Modifier modifier, int levelOffset) {
        this.lanes = List.copyOf(lanes);
        this.modifier = modifier;
        this.levelOffset = levelOffset;
    }

    /** Creates the specified type with the wave's scaled hit points. */
    public Enemy create(EnemyType type, int wave) {
        return type.spawn(lanes.get(0), 1, wave + levelOffset, modifier.enemyHp(1), modifier.enemySpeed(1));
    }

    /** Creates one scheduled spawn on its assigned lane. */
    public Enemy create(SpawnGroup group, int index, int groupIndex) {
        PathRoute lane = lanes.get(group.lane(index, groupIndex, lanes.size()));
        Enemy enemy = group.getType().spawn(lane, group.getFloor(), group.getWave() + levelOffset,
                modifier.enemyHp(1), modifier.enemySpeed(1));
        if (group.isChampion(index)) {
            enemy.makeChampion();
        }
        return enemy;
    }
}
