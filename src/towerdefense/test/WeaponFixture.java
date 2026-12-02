/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies straight lanes and controlled enemy positions for weapon tests.
 */
package towerdefense.test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Independent battlefield for each deterministic weapon example. */
final class WeaponFixture {
    private WeaponFixture() { }

    static World field() {
        TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        for (TileType[] row : tiles) Arrays.fill(row, TileType.GROUND);
        return World.climb(new GameMap(tiles, lane(5, false)), List.of(), Modifier.NONE,
                1, 20, false, List.of(TowerType.BALLISTA));
    }

    static PathRoute lane(int fixed, boolean vertical) {
        List<Point> cells = new ArrayList<>();
        for (int i = 0; i < (vertical ? GameConfig.MAP_ROWS : GameConfig.MAP_COLS); i++) {
            cells.add(vertical ? new Point(fixed, i) : new Point(i, fixed));
        }
        return new PathRoute(cells);
    }

    static Enemy target(World world, PathRoute lane, double distance, double speed) {
        Enemy enemy = new Enemy(lane, 1000, speed, 0, 1, Sprite.GOBLIN) {
            { startAt(distance); }
        };
        world.addEnemy(enemy);
        return enemy;
    }

    static Enemy target(World world, double distance) {
        return target(world, world.getMap().getRoute(), distance, 0);
    }

    static ClimbTower tower(World world, TowerType type, Mastery mastery) {
        ClimbTower tower = new ClimbTower(0, 5, type, world.getModifier());
        if (mastery != null) {
            tower.upgrade();
            tower.upgrade();
            tower.selectMastery(mastery);
        }
        return tower;
    }

    static void near(double actual, double expected) {
        assert Math.abs(actual - expected) < 1e-8 : actual + " expected " + expected;
    }

    static double lost(Enemy enemy) {
        return enemy.getExactMaxHp() - enemy.getExactHp();
    }
}
