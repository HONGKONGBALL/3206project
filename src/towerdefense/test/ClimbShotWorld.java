/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Prepares repeatable combat and placement fixtures for gallery captures.
 */
package towerdefense.test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.PathRoute;

/** Constructs representative game states for the headless screenshot driver. */
public final class ClimbShotWorld {
    private static final List<TowerType> SIX = List.of(TowerType.BALLISTA, TowerType.TESLA_COIL,
            TowerType.CHILL_BEACON, TowerType.BOMBARD, TowerType.VENOM_SPIRE, TowerType.WAR_BANNER);
    private static final int[][] NEIGHBOURS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    private ClimbShotWorld() { }

    /** Copies the chosen map and wave schedule into a board with the six-tower catalogue. */
    public static World board(ClimbRun run, World original) {
        return World.climb(original.getMap(), schedule(original), original.getModifier(),
                run.getFloor(), run.getLives(), false, SIX);
    }

    /** Copies the floor's wave groups in chronological order. */
    public static List<SpawnGroup> schedule(World original) {
        List<SpawnGroup> groups = new ArrayList<>();
        for (int wave = 1; wave <= original.getTotalWaves(); wave++) groups.addAll(original.getWaveGroups(wave));
        return groups;
    }

    static void finishWave(World world, boolean clear) {
        world.startNextWave();
        while (world.getState() == GameState.WAVE) {
            world.update(GameConfig.STEP);
            if (clear) {
                for (Enemy enemy : List.copyOf(world.getEnemies())) {
                    if (enemy.isTargetable()) world.damageEnemy(enemy, enemy.getMaxHp() * 3);
                }
            }
        }
    }

    /** Settles every wave of a floor with scripted kills or escapes. */
    public static void finish(World world, boolean clear) {
        while (world.getState() == GameState.BUILD) finishWave(world, clear);
    }

    /** Places the level-three Ballista and two eligible partners on Mill Stream. */
    public static Tower fusionParents(World world) throws Exception {
        world.getPlayer().earn(650);
        Tower selected = build(world, TowerType.BALLISTA, new Point(7, 4), 3);
        build(world, TowerType.TESLA_COIL, new Point(8, 4), 3);
        build(world, TowerType.BOMBARD, new Point(6, 4), 3);
        return selected;
    }

    /** Finds the free build tile closest to the lower-right corner. */
    public static Point corner(World world) {
        return site(world, world.getMap().cols() - 1, world.getMap().rows() - 1, false);
    }

    /** Populates a running wave with paid-for towers, active enemies and a flying projectile. */
    public static void populate(World world, int floor) throws Exception {
        // Complete the opening waves so the composition has a mid-floor HUD and the earned wallet.
        for (int wave = 1; wave < world.getTotalWaves() - 1; wave++) finishWave(world, true);
        world.getPlayer().earn(2000);
        PathRoute lane = world.getMap().getRoute();
        Point near = lane.getTile((int) (lane.getLength() * 0.20));
        Tower archer = build(world, TowerType.BALLISTA, site(world, near.x, near.y, false), 3);
        world.masterTower(archer, floor % 2 == 0 ? Mastery.SIEGE_BOLT : Mastery.REPEATER);
        Point middle = lane.getTile((int) (lane.getLength() * 0.48));
        Point pair = site(world, middle.x, middle.y, true);
        Tower base = build(world, TowerType.TESLA_COIL, pair, 3);
        TowerType partner = floor % 2 == 0 ? TowerType.BALLISTA : TowerType.VENOM_SPIRE;
        world.fuseTowers(base, build(world, partner, neighbour(world, pair), 3));
        Point bend = lane.getTile((int) (lane.getLength() * 0.68));
        Point standard = site(world, bend.x, bend.y, true);
        Tower carrier = build(world, TowerType.CHILL_BEACON, standard, 3);
        world.masterTower(carrier, Mastery.BRITTLE);
        world.fuseTowers(carrier, build(world, TowerType.WAR_BANNER, neighbour(world, standard), 3));
        Point outer = lane.getTile((int) (lane.getLength() * 0.85));
        build(world, TowerType.BOMBARD, site(world, outer.x, outer.y, false), 2);
        world.getPlayer().spend(world.getPlayer().getGold() - (80 + floor * 7));
        world.startNextWave();
        for (int tick = 0; tick < ClimbConfig.ticks(GameConfig.BANNER_TIME) + 1; tick++) {
            world.update(GameConfig.STEP);
        }
        List<SpawnGroup> wave = world.getWaveGroups(world.getCurrentWave());
        for (int i = 0; i < 10; i++) {
            PathRoute route = world.getMap().getLanes().get(i % world.getMap().getLanes().size());
            Form form = (Form) wave.get(i % wave.size()).getType();
            ClimbShotReadability.enemy(world, route, form, floor, route.getLength() * (0.10 + 0.075 * i), 1);
        }
        for (int tick = 0; tick < 180; tick++) {
            world.update(GameConfig.STEP);
            if (tick >= 6 && !world.getProjectiles().isEmpty()) return;
        }
        throw new IllegalStateException("Expected a visible projectile on floor " + floor);
    }

    static Tower build(World world, TowerType type, Point point, int level) throws Exception {
        Tower tower = world.placeTower(type, point.x, point.y);
        for (int i = 1; i < level; i++) world.upgradeTower(tower);
        return tower;
    }

    private static Point neighbour(World world, Point point) {
        for (int[] offset : NEIGHBOURS) {
            int x = point.x + offset[0];
            int y = point.y + offset[1];
            if (world.canPlace(x, y)) return new Point(x, y);
        }
        return null;
    }

    static Point site(World world, int x, int y, boolean pair) {
        Point best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (int row = 0; row < world.getMap().rows(); row++) {
            for (int col = 0; col < world.getMap().cols(); col++) {
                Point p = new Point(col, row);
                double distance = p.distanceSq(x, y);
                if (distance < bestDistance && world.canPlace(col, row) && (!pair || neighbour(world, p) != null)) {
                    best = p;
                    bestDistance = distance;
                }
            }
        }
        if (best == null) throw new IllegalStateException("Fixture requires a free build site");
        return best;
    }
}
