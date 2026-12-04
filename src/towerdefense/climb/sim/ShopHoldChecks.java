/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies that declining an action holds equivalent sites until the next wave clears.
 */
package towerdefense.climb.sim;

import static towerdefense.climb.run.CommandAction.*;
import static towerdefense.entity.tower.TowerType.*;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** The v2.7 two-site mastery and ordered Standard-recipe hold fixtures. */
public final class ShopHoldChecks {
    private ShopHoldChecks() { }

    /** Runs each decline through the first wave and into its next countdown. */
    public static void run() throws Exception {
        openingHolds();
        fixture(false);
        fixture(true);
    }

    private static void openingHolds() throws Exception {
        for (String option : List.of("", "CHILL_BEACON", "TESLA_COIL")) {
            ClimbRun run = ClimbRun.simulation(Difficulty.KNIGHT, 0);
            ShopPolicy shop = new ShopPolicy(true, option, false);
            run.enterDoor(new ScreenPolicy(true, shop, option, false).door(run));
            shop.countdown(run);
            var builds = run.getCommands().getHistory().stream()
                    .filter(record -> record.getAction() == BUILD).toList();
            check(builds.getFirst().getArguments().equals(List.of("BALLISTA", "13", "8")));
            check(builds.stream().noneMatch(record -> record.getArguments().getFirst().equals(option)));
        }
    }

    private static void fixture(boolean standard) throws Exception {
        TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        for (TileType[] row : tiles) Arrays.fill(row, TileType.BLOCKED);
        List<Point> line = new ArrayList<>();
        for (int x = 0; x < GameConfig.MAP_COLS; x++) {
            line.add(new Point(x, 5));
            tiles[5][x] = TileType.PATH;
        }
        for (int x : new int[]{2, 10}) {
            tiles[4][x] = TileType.GROUND;
            if (standard) tiles[4][x + 1] = TileType.GROUND;
        }
        GameMap map = new GameMap(tiles, new PathRoute(line));
        List<SpawnGroup> groups = List.of(new SpawnGroup(1, Form.IMP, 1, .2, 0, 1, false),
                new SpawnGroup(2, Form.IMP, 1, .2, 0, 1, false));
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT, 0, 1, map, groups, List.of(WAR_BANNER));
        World world = run.getWorld();
        world.getPlayer().earn(2000);
        List<ShopMove> equivalents = new ArrayList<>();
        for (int x : new int[]{2, 10}) {
            Tower gun = levelThree(world, BALLISTA, x);
            int site = BoardValue.site(gun, world.getMap().cols());
            if (standard) {
                Tower banner = levelThree(world, WAR_BANNER, x + 1);
                int other = BoardValue.site(banner, world.getMap().cols());
                check(world.getTowerActions().fusionPartners(gun).contains(banner));
                check(world.getTowerActions().fusionPartners(banner).contains(gun));
                equivalents.add(new ShopMove(world.getMap().cols(), FUSE, BALLISTA, null, true, site, other, 60, 0));
                equivalents.add(new ShopMove(world.getMap().cols(), FUSE, BALLISTA, null, true, other, site, 60, 0));
            } else {
                check(world.getTowerActions().masteryLockReason(gun, Mastery.SIEGE_BOLT).isEmpty());
                equivalents.add(new ShopMove(world.getMap().cols(), MASTER, BALLISTA, Mastery.SIEGE_BOLT, false, site, -1, Mastery.SIEGE_BOLT.getCost(), 0));
            }
        }
        String key = equivalents.get(0).holdKey();
        world.getPlayer().spend(world.getPlayer().getGold() - equivalents.get(0).price());
        ShopPolicy policy = new ShopPolicy(true, key, false);
        policy.countdown(run);
        check(policy.forked() && !policy.taken().contains(key));
        check(policy.opportunities().contains(key));
        if (standard) check(policy.opportunities().contains("STANDARD"));
        checkHeld(policy, equivalents, 1, true);
        world.startNextWave();
        check(world.getState() == GameState.WAVE);
        checkHeld(policy, equivalents, world.getCurrentWave(), true);
        world.update(GameConfig.STEP);
        for (Enemy enemy : world.getEnemies()) world.damageEnemy(enemy, 10000);
        world.update(GameConfig.STEP);
        check(world.getState() == GameState.BUILD);
        checkHeld(policy, equivalents, world.getCurrentWave() + 1, false);
        world.getPlayer().earn(equivalents.get(0).price());
        boolean completed = false;
        for (int x : new int[]{10, 2}) {
            Tower gun = world.getTowerAt(x, 4);
            if (standard) {
                Tower banner = world.getTowerAt(x + 1, 4);
                if (!world.getTowerActions().fusionPartners(gun).contains(banner)) continue;
                world.fuseTowers(banner, gun);
            } else {
                if (!world.getTowerActions().masteryLockReason(gun, Mastery.SIEGE_BOLT).isEmpty()) continue;
                world.masterTower(gun, Mastery.SIEGE_BOLT);
            }
            completed = true;
            break;
        }
        check(completed);
    }

    private static void checkHeld(ShopPolicy policy, List<ShopMove> moves, int wave, boolean held) {
        for (ShopMove move : moves) check(policy.held(move, 1, wave) == held);
        ShopMove otherCarrier = new ShopMove(GameConfig.MAP_COLS, FUSE, TESLA_COIL, null, true, 0, 1, 60, 0);
        check(!policy.held(otherCarrier, 1, wave));
    }

    private static Tower levelThree(World world, TowerType type, int x) throws Exception {
        Tower tower = world.placeTower(type, x, 4);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        return tower;
    }

    private static void check(boolean correct) {
        if (!correct) throw new AssertionError("Two-site hold mismatch.");
    }
}
