/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Creates enemies for a particular route.
 */
package towerdefense.entity.enemy;

import java.util.List;
import towerdefense.map.GameMap;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.map.PathRoute;

/** Creates each requested enemy at the spawn of this level. */
public final class EnemyFactory {
    private final GameMap map;
    private final List<PathRoute> fixedLanes;
    private final Modifier modifier;
    private final int levelOffset;

    /** Selects the lanes and spawn multipliers for a floor. */
    public EnemyFactory(List<PathRoute> lanes, Modifier modifier, int levelOffset) {
        this.map = null;
        this.fixedLanes = List.copyOf(lanes);
        this.modifier = modifier;
        this.levelOffset = levelOffset;
    }

    /** Uses the active terrain for each scheduled spawn. */
    public EnemyFactory(GameMap map, Modifier modifier, int levelOffset) {
        this.map = map;
        fixedLanes = null;
        this.modifier = modifier;
        this.levelOffset = levelOffset;
    }

    /** Creates one scheduled spawn on its assigned lane. */
    public Enemy create(SpawnGroup group, int index, int groupIndex) {
        PathRoute lane = map == null ? fixedLanes.get(group.lane(index, groupIndex, fixedLanes))
                : map.getLanes().get(group.lane(index, groupIndex, map));
        Enemy enemy = group.getType().spawn(lane, group.getFloor(), group.getWave() + levelOffset,
                modifier.enemyHp(1), modifier.enemySpeed(1));
        if (enemy instanceof towerdefense.climb.enemy.Envoy envoy) {
            envoy.assignLook(index);
        }
        if (group.isChampion(index)) {
            enemy.makeChampion();
        }
        return enemy;
    }
}
