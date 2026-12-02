/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Sets up representative active enemy silhouettes and status treatments on each biome.
 */
package towerdefense.test;

import java.awt.Point;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.PathRoute;

/** Repeats the same status comparisons on contrasting map paintings. */
public final class ClimbShotReadability {
    private ClimbShotReadability() { }

    /** Places paired shield and phase states, freeze markers, a Champion and overlapping units on a live map. */
    public static void stage(World world, int floor) throws Exception {
        PathRoute route = world.getMap().getRoute();
        double length = route.getLength();
        Point tile = route.getTile((int) (length * 0.75));
        Tower frozen = ClimbShotWorld.build(world, TowerType.BALLISTA,
                ClimbShotWorld.site(world, tile.x, tile.y, false), 1);
        frozen.freeze(2);
        world.startNextWave();
        enemy(world, route, Form.SHIELDBEARER, floor, length * 0.10, 1);
        Enemy depleted = enemy(world, route, Form.SHIELDBEARER, floor, length * 0.21, 1);
        depleted.takeDamage(depleted.getShield() + depleted.getExactHp() * 0.22, DamageKind.BYPASS_ARMOR, null, 0);
        int solid = ClimbConfig.ticks(ClimbConfig.SOLID_TIME);
        int period = solid + ClimbConfig.ticks(ClimbConfig.PHASE_TIME);
        enemy(world, route, Form.WRAITH, floor, length * 0.32, 1);
        enemy(world, route, Form.WRAITH, floor, length * 0.43, solid + 4);
        enemy(world, route, Form.WRAITH, floor, length * 0.54, period - ClimbConfig.ticks(ClimbConfig.SHIMMER_TIME / 2));
        enemy(world, route, Form.RAIDER, floor, length * 0.65, 1).makeChampion();
        enemy(world, route, Form.SNOW_STALKER, floor, length * 0.76, 1).freeze(2);
        enemy(world, route, Form.GOBLIN, floor, length * 0.87, 1);
        enemy(world, route, Form.DIRE_WOLF, floor, length * 0.87 + 0.38, 1);
    }

    static Enemy enemy(World world, PathRoute route, Form form, int floor, double distance, int ageTicks) {
        Enemy unit = form.create(route, new WaveStats(floor, Math.max(world.getCurrentWave(), 1), 1, 1));
        double step = distance / (unit.getSpeed() * ageTicks);
        for (int tick = 0; tick < ageTicks; tick++) unit.finishStep(step, world);
        world.addEnemy(unit);
        return unit;
    }
}
