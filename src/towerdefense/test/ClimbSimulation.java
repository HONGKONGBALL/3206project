/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises climb maps, schedules and combat without opening a window.
 */
package towerdefense.test;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.core.GameConfig;
import towerdefense.core.ModifierSet;
import towerdefense.core.Modifier;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;
import towerdefense.entity.tower.Targeting;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

/** Headless regression tests for the Tower Climb roster and wave schedule. */
public final class ClimbSimulation {
    private static final File MAPS = new File("data/maps/climb");
    private final GameMap map;
    private final PathRoute lane;

    private ClimbSimulation() throws Exception {
        map = MapLoader.loadClimb(new File(MAPS, "old_crossroads.txt"));
        lane = map.getRoute();
    }

    /** Runs all climb checks with Java assertions enabled. */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (!ClimbSimulation.class.desiredAssertionStatus()) {
            throw new AssertionError("Run ClimbSimulation with -ea.");
        }
        ClimbSimulation tests = new ClimbSimulation();
        tests.maps();
        tests.malformed();
        tests.lanes();
        tests.workedWaves();
        tests.patterns();
        new ClimbCombatChecks(tests.map).run();
        new ClimbTimingChecks(tests.map).run();
        WeaponChecks.run();
        TowerChecks.run();
        CommerceChecks.run();
        new ResolverChecks().run();
        BattleRevisionChecks.run();
        RelicChecks.run();
        towerdefense.climb.run.OfferChecks.run();
        RunChecks.run();
        ClimbScoreChecks.run();
        System.out.println("C84 PASS");
        MapCoverageChecks.run();
        BalanceExampleChecks.run();
        towerdefense.ui.ClimbUiChecks.run();
        towerdefense.climb.run.DrawVectorChecks.run();
        ReplayChecks.run();
        CombatBoundaryChecks.run();
        towerdefense.entity.enemy.BossFixtureChecks.run(new java.io.PrintWriter(java.io.Writer.nullWriter()));
        System.out.println("C101 PASS");
        System.out.println("C102 PASS");
        if (Boolean.getBoolean("climb.baseline")) {
            towerdefense.climb.sim.PolicyChecks.run();
            System.out.println("C104 PASS");
            PurchaseOrderChecks.run();
            System.out.println("C109 PASS");
            FiringSnapshotChecks.run(new java.io.PrintWriter(java.io.Writer.nullWriter()));
            System.out.println("C110 PASS");
            BoundaryEvidence.summitScoreChecks(new java.io.PrintWriter(java.io.Writer.nullWriter()));
            System.out.println("C111 PASS");
            System.out.println("V2.8 BASELINE RULE CHECKS PASSED");
            return;
        }
        SummitReplay.verify(null);
        towerdefense.climb.sim.PolicyChecks.run();
        System.out.println("C104 PASS");
        towerdefense.climb.sim.ResultReplayChecks.run();
        towerdefense.climb.sim.ShopHoldChecks.run();
        System.out.println("C106 PASS");
        towerdefense.climb.sim.ReleaseFixtureChecks.run();
        PurchaseOrderChecks.run();
        System.out.println("C109 PASS");
        FiringSnapshotChecks.run(new java.io.PrintWriter(java.io.Writer.nullWriter()));
        System.out.println("C110 PASS");
        BoundaryEvidence.summitScoreChecks(new java.io.PrintWriter(java.io.Writer.nullWriter()));
        System.out.println("C111 PASS");
        sharedModifiers();
        testMissingMusic();
        assert MusicPlayer.realLoopsStarted() == 0 : "checks played real audio";
        System.out.println("ALL CLIMB TESTS PASSED");
    }

    private static void sharedModifiers() {
        Modifier rules = new Modifier() {
            /** Doubles the supplied damage. */
            @Override
            public int towerDamage(TowerType type, int damage) { return damage * 2; }

            /** Discounts a build by ten gold. */
            @Override
            public int buildCost(TowerType type, int cost) { return cost - 10; }
        };
        TowerType type = TowerType.BALLISTA;
        ModifierSet pair = new ModifierSet(List.of(rules, rules));
        assert pair.towerDamage(type, 10) == 40 && pair.buildCost(type, 50) == 30;
        assert Modifier.NONE.towerDamage(type, 10) == 10;
        assert Modifier.NONE.enemySpeed(1.5) == 1.5;
        assert Modifier.NONE.waveBonus(20, 100) == 20;
    }

    private static void testMissingMusic() {
        MusicPlayer music = new MusicPlayer(new File(GameConfig.MUSIC_DIR));
        music.play("missing");
        assert music.getProblem() != null && music.getProblem().contains("missing.wav");
        assert music.getProblem() != null && music.getProblem().startsWith("Music unavailable");
        assert !music.isMuted();
        music.setMuted(true);
        assert music.isMuted();
        music.close();
    }

    private void maps() throws Exception {
        String[] names = {"mill_stream", "old_crossroads", "frozen_lake", "twin_passes",
                "lava_switchback", "caldera_fork", "spire_gate"};
        int[][] lengths = {{57}, {29, 25}, {74}, {26, 27}, {34}, {28, 30}, {32, 31, 20}};
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        Graphics2D g = new BufferedImage(800, 480, BufferedImage.TYPE_INT_ARGB).createGraphics();
        for (int m = 0; m < names.length; m++) {
            GameMap level = MapLoader.loadClimb(new File(MAPS, names[m] + ".txt"));
            assert level.getLanes().size() == lengths[m].length;
            World world = new World(level, List.of());
            for (int i = 0; i < lengths[m].length; i++) {
                PathRoute route = level.getLanes().get(i);
                assert route.getLength() == lengths[m][i] : names[m];
                for (int t = 0; t < route.getTileCount(); t++) {
                    assert !world.canPlace(route.getTile(t).x, route.getTile(t).y);
                }
            }
            if (m < 2) {
                Enemy boss = Form.ELDER_TREANT.spawn(level.getLanes().get(0), 3, 4, 1, 1);
                assert boss.getRoute().getTile(0).equals(new Point(0, m == 0 ? 1 : 3));
            }
            level.render(g);
        }
        g.dispose();
        System.out.println("C1 PASS");
    }

    private void malformed() throws Exception {
        List<String> original = Files.readAllLines(new File(MAPS, "mill_stream.txt").toPath());
        String route = original.get(12);
        reject(original, 13, route, "Duplicate lane");
        reject(original, 13, route.replace("(17,1)", "(8,1) (17,1)"), "Duplicate lane");
        reject(original, 12, route.replace("(17,1)", "(17,2)"), "Diagonal");
        reject(original, 12, route.replace("(0,1)", "(1,1)"), "start on S");
        reject(original, 12, route.replace("(18,8)", "(18,9)"), "end on B");
        reject(original, 12, route + " rubbish", "Malformed");
        reject(original, 12, route.replace("(17,1)", "(20,1)"), "outside map");
        reject(original, 0, "#" + original.get(0).substring(1), "Uncovered road");
        reject(original, 0, "S" + original.get(0).substring(1), "Unused entrance");
        reject(original, 1, "S." + original.get(1).substring(2), "must be #");
        reject(original, 0, original.get(0).substring(1), "columns");
        reject(original, 0, "?" + original.get(0).substring(1), "Unknown tile");
        reject(original, 0, "B" + original.get(0).substring(1), "Duplicate base");
        reject(original, 1, original.get(1).replace('S', '#'), "Missing entrance");
        reject(original, 8, original.get(8).replace('B', 'X'), "Missing base");
        reject(original, 12, "route: (0,1)", "two waypoints");
        reject(original, 12, "lane:", "Expected a route:");
        List<String> summit = Files.readAllLines(new File(MAPS, "spire_gate.txt").toPath());
        int second = summit.indexOf("phase: 4") + 1;
        // A trap on the outer west road must still be rejected before phase 2.
        reject(summit, second - 1, "trap: rune (3,8)", "phase 2");
        reject(summit, summit.size(), "trap: oil (0,0)", "requires road");
        System.out.println("C2 PASS");
    }

    private void reject(List<String> rows, int index, String replacement, String reason) throws Exception {
        List<String> copy = new ArrayList<>(rows);
        if (index == rows.size()) copy.add(replacement);
        else copy.set(index, replacement);
        Path file = Files.createTempFile("climb-map-", ".txt");
        try {
            Files.write(file, copy);
            MapLoader.loadClimb(file.toFile());
            throw new AssertionError(reason);
        } catch (ConfigFormatException ex) {
            if (index == rows.size()) assert ex.getLine() == index + 1 : ex.getMessage();
            assert ex.getMessage().contains(reason) && ex.getFileName().equals(file.getFileName().toString())
                    : ex.getMessage();
        } finally {
            Files.delete(file);
        }
    }

    private void lanes() {
        List<SpawnGroup> groups = List.of(group(Form.GOBLIN, 3), group(Form.SHAMAN, 2), group(Form.ELDER_TREANT, 1));
        World world = new World(map, groups);
        for (int wave = 1; wave <= 2; wave++) {
            world.startNextWave();
            world.update(GameConfig.STEP);
        }
        world.startNextWave();
        world.update(GameConfig.STEP);
        int[] expected = {0, 0, 1, 0, 1, 0};
        for (int i = 0; i < expected.length; i++) {
            assert world.getEnemies().get(i).getRoute() == map.getLanes().get(expected[i]);
        }
        Enemy nearestGate = Targeting.FIRST.select(world.getEnemies(),
                TowerType.BALLISTA.create(0, 0, world.getModifier())).orElseThrow();
        assert nearestGate.getRoute() == map.getLanes().get(1);
        System.out.println("C3 PASS");
    }

    private SpawnGroup group(Form form, int count) {
        return new SpawnGroup(3, form, count, 0, 0, 1, false);
    }

    private void workedWaves() {
        List<SpawnGroup> first = WaveGenerator.generate(1, 4, Act.GREENWOOD, 1, false, new Random(4));
        check(first.get(0), Form.GOBLIN, 10, 0, .8);
        assert Form.GOBLIN.spawn(lane, 1, 1, 1, 1).getHp() == 55;
        List<SpawnGroup> all = WaveGenerator.generate(3, 4, Act.GREENWOOD, 1, false, new Random(4));
        List<SpawnGroup> last = all.stream().filter(g -> g.getWave() == 4).toList();
        assert last.size() == 3;
        check(last.get(0), Form.GOBLIN, 9, 0, .8);
        check(last.get(1), Form.SHAMAN, 3, 4, 2.5);
        check(last.get(2), Form.ELDER_TREANT, 1, 0, 0);
        List<SpawnGroup> horde = WaveGenerator.generate(3, 4, Act.GREENWOOD, 1.4, false, new Random(4))
                .stream().filter(g -> g.getWave() == 4).toList();
        check(horde.get(0), Form.GOBLIN, 13, 0, .8);
        check(horde.get(1), Form.SHAMAN, 4, 4, 2.5);
        check(horde.get(2), Form.ELDER_TREANT, 1, 0, 0);
        World world = new World(map, all);
        for (int wave = 1; wave <= 4; wave++) {
            world.startNextWave();
            world.update(GameConfig.STEP);
            if (wave < 4) {
                while (world.getState() == GameState.WAVE) {
                    for (Enemy enemy : world.getEnemies()) {
                        world.damageEnemy(enemy, 10000);
                    }
                    world.update(GameConfig.STEP);
                }
            }
        }
        assert world.getEnemies().size() == 2;
        assert world.getEnemies().get(1).getMaxHp() == 92;
        Enemy boss = world.getEnemies().get(0);
        assert boss.isBoss() && boss.getHp() == 2400 && boss.getRoute() == lane;
        System.out.println("C4 PASS");
    }

    private void check(SpawnGroup group, Form form, int count, double start, double interval) {
        assert group.getType() == form && group.getCount() == count;
        assert group.getStartDelay() == start && group.getInterval() == interval;
    }

    private void patterns() {
        for (int floor = 1; floor <= 9; floor++) {
            Act act = Act.values()[(floor - 1) / 3];
            List<SpawnGroup> groups = WaveGenerator.generate(floor, 5, act, 1.4, true, new Random(floor));
            List<Form> previous = List.of();
            for (int w = 1; w <= 5; w++) {
                List<Form> pattern = new ArrayList<>();
                for (SpawnGroup group : groups) {
                    if (group.getWave() == w && !group.getType().isBoss()) {
                        assert group.isChampion(0) == pattern.isEmpty() && !group.isChampion(1);
                        pattern.add((Form) group.getType());
                    }
                }
                assert !pattern.equals(previous);
                previous = pattern;
            }
        }
        List<SpawnGroup> horde = WaveGenerator.generate(1, 4, Act.GREENWOOD, 1.4, false, new Random(1));
        check(horde.get(0), Form.GOBLIN, 14, 0, .8);
        List<SpawnGroup> summit = WaveGenerator.generate(10, 6, Act.SUMMIT, 1, true, new Random(1));
        List<Form> fixed = List.of(Form.DIRE_WOLF, Form.IMP, Form.RAIDER, Form.SHAMAN, Form.SHIELDBEARER,
                Form.SNOW_STALKER, Form.SPIRE_WARDEN, Form.MAGMA_BLOB, Form.WRAITH, Form.SHIELDBEARER, Form.WRAITH, Form.SHAMAN,
                Form.IMP, Form.ENVOY, Form.SPIRE_WARDEN);
        assert summit.stream().map(SpawnGroup::getType).toList().equals(fixed);
        assert summit.get(summit.size() - 1).getType() == Form.SPIRE_WARDEN;
        assert summit.stream().map(SpawnGroup::getCount).toList().equals(
                List.of(20, 30, 16, 5, 6, 16, 1, 9, 11, 6, 9, 8, 90, 7, 1));
        World world = new World(map, summit);
        world.startNextWave();
        world.update(GameConfig.STEP);
        assert world.getEnemies().get(0).isChampion();
        assert world.getEnemies().get(0).getMaxHp() == Math.round(30 * 2.26 * 4);
        System.out.println("C5 PASS");
    }

}
