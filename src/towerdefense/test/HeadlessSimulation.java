/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Checks the level files, game rules and deterministic reference build.
 */
package towerdefense.test;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import towerdefense.audio.MusicPlayer;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.effect.SlowEffect;
import towerdefense.entity.enemy.Boss;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.enemy.Grunt;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.enemy.EnemyType;
import towerdefense.entity.enemy.Tank;
import towerdefense.entity.projectile.Projectile;
import towerdefense.entity.tower.ArrowTower;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.ConfigFormatException;
import towerdefense.exception.GameException;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.exception.InvalidActionException;
import towerdefense.exception.InvalidPlacementException;
import towerdefense.io.HighScoreStore;
import towerdefense.io.SaveGameStore;
import towerdefense.io.ScoreEntry;
import towerdefense.io.MapLoader;
import towerdefense.io.WaveLoader;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Repeatable tests that advance the simulation one fixed step at a time. */
public final class HeadlessSimulation {
    private static final File LEVEL = new File(GameConfig.LEVEL_FILE);

    private HeadlessSimulation() {
    }

    /** Runs the milestone tests with Java assertions enabled. */
    public static void main(String[] args) throws IOException, GameException {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true;
        if (!assertionsEnabled) {
            System.err.println("Enable assertions with -ea to run HeadlessSimulation.");
            System.exit(1);
        }
        testLevelGeometry();
        testBadMaps();
        testGruntEscape();
        testUndefendedGame();
        testTowerPlacement();
        testArrowKill();
        testTankArmor();
        testSlow();
        testUpgradesAndSale();
        testWaveHitPoints();
        World reference = testReferenceBuild();
        testRepeatability(reference);
        testBadWaves();
        testAutomaticWaveStart();
        testKnockback();
        testFusion();
        testSaveGame();
        testHighScores();
        testMissingMusic();
        testModifiers();
        assert MusicPlayer.realLoopsStarted() == 0 : "checks played real audio";
        System.out.println("ALL TESTS PASSED");
    }

    private static void testLevelGeometry() throws IOException, ConfigFormatException {
        GameMap map = MapLoader.load(LEVEL);
        PathRoute route = map.getRoute();
        assert route.getTileCount() == 34;
        assert route.getLength() == 33;
        assert route.getTile(0).equals(new Point(0, 1));
        assert route.getTile(route.getTileCount() - 1).equals(new Point(19, 9));
        int buildable = 0;
        int blocked = 0;
        for (int row = 0; row < GameConfig.MAP_ROWS; row++) {
            for (int col = 0; col < GameConfig.MAP_COLS; col++) {
                TileType tile = map.getTile(col, row);
                if (tile.isBuildable()) {
                    buildable++;
                }
                if (tile == TileType.BLOCKED) {
                    blocked++;
                }
            }
        }
        assert buildable == 140;
        assert blocked == 66;
        System.out.println("T1 PASS");
    }

    private static void testBadMaps() throws IOException {
        List<String> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(LEVEL))) {
            String line;
            while ((line = reader.readLine()) != null) {
                rows.add(line);
            }
        }
        checkBadRow(rows, 5, "S" + rows.get(4).substring(1), 5);
        // A spur in the first row creates a fork on the second row.
        checkBadRow(rows, 1, "..#" + rows.get(0).substring(3), 2);
        checkBadRow(rows, 8, rows.get(7).substring(1), 8);
        System.out.println("T2 PASS");
    }

    private static void checkBadRow(List<String> rows, int changedLine, String replacement,
                                    int expectedLine) throws IOException {
        File file = File.createTempFile("bad-map-", ".txt");
        file.deleteOnExit();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < rows.size(); i++) {
                writer.write(i + 1 == changedLine ? replacement : rows.get(i));
                writer.newLine();
            }
        }
        try {
            MapLoader.load(file);
            assert false : "Expected a format error for " + file;
        } catch (ConfigFormatException e) {
            assert e.getLine() == expectedLine : e.getMessage();
            assert e.getFileName().equals(file.getName()) : e.getMessage();
            assert e.getMessage().contains(file.getName()) : e.getMessage();
            assert e.getMessage().contains("line " + expectedLine) : e.getMessage();
        }
    }

    private static void testGruntEscape() throws IOException, ConfigFormatException {
        GameMap map = MapLoader.load(LEVEL);
        World world = new World(map, Collections.emptyList());
        Grunt grunt = new Grunt(map.getRoute(), GameConfig.FIRST_WAVE);
        world.addEnemy(grunt);
        assert grunt.getX() == 0.5 && grunt.getY() == 1.5;
        assert world.getEnemies().size() == 1;
        assert grunt.getHp() == 60 && world.getPlayer().getGold() == 150;
        assert world.getPlayer().getLives() == 20;

        int steps = 0;
        while (world.getPlayer().getLives() == 20 && steps * GameConfig.STEP <= 22.1) {
            world.update(GameConfig.STEP);
            steps++;
            if (steps == 180) {
                // Three seconds puts the Grunt half a tile past the first corner.
                assert Math.abs(grunt.getX() - 4.5) < 1e-9;
                assert Math.abs(grunt.getY() - 2.0) < 1e-9;
            }
        }
        double elapsed = steps * GameConfig.STEP;
        assert Math.abs(elapsed - 22.0) <= 0.1 : elapsed;
        assert world.getPlayer().getLives() == 19;
        assert !grunt.isAlive() && world.getEnemies().isEmpty();
        assert grunt.getX() == 19.5 && grunt.getY() == 9.5;
        world.update(GameConfig.STEP);
        assert world.getPlayer().getLives() == 19 && world.getPlayer().getGold() == 150;
        System.out.println("T3 PASS (" + steps + " steps, " + elapsed + " s)");
    }

    private static void testTowerPlacement() throws IOException, GameException {
        World world = new World(MapLoader.load(LEVEL), Collections.emptyList());
        checkInvalidPlacement(world, -1, 0);
        checkInvalidPlacement(world, 1, 1);
        checkInvalidPlacement(world, 10, 0);
        world.placeTower(TowerType.ARROW, 0, 0);
        checkInvalidPlacement(world, 0, 0);

        world.getPlayer().spend(83);
        assert world.getPlayer().getGold() == 17;
        assert world.canPlace(1, 0);
        try {
            world.placeTower(TowerType.ARROW, 1, 0);
            assert false : "Expected insufficient gold.";
        } catch (InsufficientGoldException e) {
            assert e.getRequired() == 50 && e.getAvailable() == 17;
        }
        assert world.getPlayer().getGold() == 17;
        assert world.canPlace(1, 0) && world.getTowers().size() == 1;
        System.out.println("T5 PASS");
    }

    private static void checkInvalidPlacement(World world, int col, int row)
            throws InsufficientGoldException {
        int gold = world.getPlayer().getGold();
        int towers = world.getTowers().size();
        assert !world.canPlace(col, row);
        try {
            world.placeTower(TowerType.ARROW, col, row);
            assert false : "Expected invalid placement at " + col + ", " + row;
        } catch (InvalidPlacementException e) {
            assert world.getPlayer().getGold() == gold;
            assert world.getTowers().size() == towers;
        }
    }

    private static void testArrowKill() throws IOException, GameException {
        GameMap map = MapLoader.load(LEVEL);
        World world = new World(map, Collections.emptyList());
        Tower tower = world.placeTower(TowerType.ARROW, 2, 2);
        Grunt grunt = new Grunt(map.getRoute(), GameConfig.FIRST_WAVE);
        world.addEnemy(grunt);

        world.update(GameConfig.STEP);
        assert world.getProjectiles().size() == 1;
        Projectile arrow = world.getProjectiles().get(0);
        assert arrow.getX() == tower.getX() && arrow.getY() == tower.getY();
        int steps = 1;
        while (!world.getEnemies().isEmpty() && steps * GameConfig.STEP < 22.1) {
            world.update(GameConfig.STEP);
            steps++;
        }
        assert grunt.getHp() == 0 && !grunt.isAlive() && world.getEnemies().isEmpty();
        assert world.getPlayer().getGold() == 105;
        assert world.getPlayer().getScore() == 50;
        assert world.getPlayer().getLives() == 20;
        for (int i = 0; i < 5; i++) {
            world.update(GameConfig.STEP);
        }
        assert world.getEnemies().isEmpty() && world.getProjectiles().isEmpty();
        assert world.getPlayer().getGold() == 105 && world.getPlayer().getScore() == 50;
        System.out.println("T6 PASS");
    }

    private static void testUndefendedGame() throws IOException, ConfigFormatException {
        World world = new World(MapLoader.load(LEVEL), WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        assert world.getCurrentWave() == 0 && world.getTotalWaves() == 10;
        for (int step = 0; step < 6000 && world.getState() != GameState.GAME_OVER; step++) {
            if (world.getState() == GameState.BUILD) {
                world.startNextWave();
            }
            world.update(GameConfig.STEP);
        }
        assert world.getState() == GameState.GAME_OVER && world.getCurrentWave() == 2;
        assert world.getPlayer().getLives() == 0 && world.getPlayer().getGold() == 175;
        assert world.getPlayer().getScore() == 100;
        assert world.getStats().getWavesCleared() == 1 && world.getStats().getEscaped() == 20;
        System.out.println("T4 PASS");
    }

    private static void testTankArmor() throws IOException, ConfigFormatException {
        Tank tank = new Tank(MapLoader.load(LEVEL).getRoute(), 1);
        tank.takeDamage(10);
        assert tank.getHp() == 296;
        tank.takeDamage(3);
        assert tank.getHp() == 295;
        System.out.println("T7 PASS");
    }

    private static void testWaveHitPoints() throws IOException, ConfigFormatException {
        EnemyFactory factory = new EnemyFactory(MapLoader.load(LEVEL).getRoute());
        assert factory.create(EnemyType.BOSS, 10).getHp() == 4200;
        assert factory.create(EnemyType.TANK, 9).getHp() == 780;
        System.out.println("T10 PASS");
    }

    private static void testSlow() throws IOException, ConfigFormatException {
        GameMap map = MapLoader.load(LEVEL);
        World world = new World(map, Collections.emptyList());
        Grunt grunt = new Grunt(map.getRoute(), 1);
        world.addEnemy(grunt);
        grunt.applyEffect(new SlowEffect(0.7, 1.5));
        world.update(0.2);
        assert Math.abs(grunt.getCurrentSpeed() - 1.05) < 1e-9;
        assert Math.abs(grunt.getDistanceTravelled() - 0.21) < 1e-9;
        SlowEffect stronger = new SlowEffect(0.5, 1.5);
        grunt.applyEffect(stronger);
        world.update(0.5);
        grunt.applyEffect(new SlowEffect(0.7, 1.5));
        assert stronger.getRemainingDuration() == 1.5 && grunt.getCurrentSpeed() == 0.75;
        world.update(1.4);
        assert grunt.getCurrentSpeed() == 0.75;
        world.update(0.1);
        assert grunt.getCurrentSpeed() == grunt.getSpeed();
        Boss boss = new Boss(map.getRoute(), 1);
        boss.applyEffect(new SlowEffect(0.5, 1.5));
        assert boss.getCurrentSpeed() == 0.7;
        System.out.println("T8 PASS");
    }

    private static void testUpgradesAndSale() throws IOException, GameException {
        World world = new World(MapLoader.load(LEVEL), Collections.emptyList());
        ArrowTower tower = (ArrowTower) world.placeTower(TowerType.ARROW, 6, 4);
        assert tower.getUpgradeCost() == 40;
        world.upgradeTower(tower);
        assert world.getPlayer().getGold() == 60 && tower.getUpgradeCost() == 60;
        world.upgradeTower(tower);
        assert tower.isMaxLevel() && tower.getDamage() == 20 && tower.getRange() == 3.5;
        try {
            world.upgradeTower(tower);
            assert false : "Expected the level limit to refuse the upgrade.";
        } catch (InvalidActionException e) {
            assert tower.getLevel() == 3 && world.getPlayer().getGold() == 0;
        }
        assert tower.getSellValue() == 90;
        int refund = world.sellTower(tower);
        assert refund == 90 && world.getPlayer().getGold() == 90;
        assert world.getTowers().isEmpty() && world.canPlace(6, 4);
        System.out.println("T9 PASS");
    }

    private static World testReferenceBuild() throws IOException, GameException {
        World world = playReference(true);
        assert world.getState() == GameState.VICTORY && world.getPlayer().getLives() >= 1
                : "Reference build lost in wave " + world.getCurrentWave();
        System.out.println("T11 PASS");
        return world;
    }

    private static void testRepeatability(World first) throws IOException, GameException {
        World second = playReference(false);
        assert second.getState() == first.getState();
        assert second.getPlayer().getGold() == first.getPlayer().getGold();
        assert second.getPlayer().getLives() == first.getPlayer().getLives();
        assert second.getPlayer().getScore() == first.getPlayer().getScore();
        System.out.println("T12 PASS");
    }

    private static World playReference(boolean print) throws IOException, GameException {
        World world = new World(MapLoader.load(LEVEL), WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        while (world.getState() == GameState.BUILD) {
            int wave = world.getCurrentWave() + 1;
            prepareReferenceWave(world, wave);
            world.startNextWave();
            while (world.getState() == GameState.WAVE) {
                world.update(GameConfig.STEP);
            }
            if (print && world.getStats().getWavesCleared() == wave) {
                System.out.println("T11 wave " + wave + " cleared, lives " + world.getPlayer().getLives());
            }
        }
        if (print) {
            System.out.println("T11 final " + world.getState() + ", lives " + world.getPlayer().getLives()
                    + ", gold " + world.getPlayer().getGold() + ", score " + world.getPlayer().getScore());
        }
        return world;
    }

    private static void prepareReferenceWave(World world, int wave) throws GameException {
        if (wave == 1) {
            world.placeTower(TowerType.ARROW, 6, 4);
            world.placeTower(TowerType.ARROW, 2, 3);
        } else if (wave == 2) {
            world.placeTower(TowerType.CANNON, 3, 3);
        } else if (wave == 3) {
            world.placeTower(TowerType.ICE, 3, 2);
        } else if (wave == 4) {
            upgradeAt(world, 6, 4);
            upgradeAt(world, 6, 4);
        } else if (wave == 5) {
            world.placeTower(TowerType.ARROW, 7, 4);
            world.placeTower(TowerType.CANNON, 5, 4);
            upgradeAt(world, 2, 3);
        } else if (wave == 6) {
            upgradeAt(world, 2, 3);
            world.placeTower(TowerType.ARROW, 6, 5);
        } else if (wave == 7) {
            world.placeTower(TowerType.ARROW, 7, 5);
            world.placeTower(TowerType.CANNON, 8, 4);
            world.placeTower(TowerType.ICE, 10, 4);
        } else if (wave == 8) {
            upgradeAt(world, 7, 4);
            upgradeAt(world, 7, 4);
            world.placeTower(TowerType.ARROW, 13, 5);
        } else if (wave == 9) {
            world.placeTower(TowerType.CANNON, 11, 4);
            upgradeAt(world, 6, 5);
            upgradeAt(world, 6, 5);
            world.placeTower(TowerType.ARROW, 17, 7);
            world.placeTower(TowerType.ARROW, 13, 4);
        } else if (wave == 10) {
            world.placeTower(TowerType.CANNON, 8, 5);
            world.placeTower(TowerType.ICE, 14, 4);
            upgradeAt(world, 7, 5);
            upgradeAt(world, 7, 5);
        }
    }

    private static void upgradeAt(World world, int col, int row) throws GameException {
        for (Tower tower : world.getTowers()) {
            if (tower.getCol() == col && tower.getRow() == row) {
                world.upgradeTower(tower);
                return;
            }
        }
        throw new AssertionError("Missing reference tower at " + col + ", " + row);
    }

    private static void testAutomaticWaveStart() throws IOException, ConfigFormatException {
        World world = new World(MapLoader.load(LEVEL), WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        assert world.getSecondsToNextWave() == 0;
        world.enableAutoStart();
        for (int i = 0; i < Math.round(600 / GameConfig.STEP); i++) world.update(GameConfig.STEP);
        assert world.getState() == GameState.BUILD && world.getCurrentWave() == 0;
        assert world.getSecondsToNextWave() == Double.POSITIVE_INFINITY;
        world.togglePause();
        assert world.getSecondsToNextWave() == Double.POSITIVE_INFINITY;
        world.togglePause();
        world.startNextWave();
        assert world.getState() == GameState.WAVE && world.getCurrentWave() == 1;
        while (world.getState() == GameState.WAVE) world.update(GameConfig.STEP);
        assert world.getSecondsToNextWave() == GameConfig.NEXT_WAVE_DELAY;
        int steps = (int) Math.round(GameConfig.NEXT_WAVE_DELAY / GameConfig.STEP);
        for (int i = 1; i < steps; i++) world.update(GameConfig.STEP);
        assert world.getState() == GameState.BUILD && world.getCurrentWave() == 1;
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.WAVE && world.getCurrentWave() == 2;
        System.out.println("T14 PASS");
    }

    private static void testKnockback() throws IOException, ConfigFormatException {
        GameMap map = MapLoader.load(LEVEL);
        World world = new World(map, Collections.emptyList());
        PathRoute route = map.getRoute();
        checkSlide(world, new Grunt(route, 1), new Grunt(route, 1), 0.4);
        checkSlide(world, new Tank(route, 1), new Tank(route, 1), 0.2);

        Boss boss = new Boss(route, 1);
        Boss control = new Boss(route, 1);
        boss.update(1, world);
        control.update(1, world);
        boss.knockBack(0.4);
        boss.update(0.1, world);
        control.update(0.1, world);
        assert boss.getDistanceTravelled() == control.getDistanceTravelled();

        Grunt spawn = new Grunt(route, 1);
        spawn.knockBack(0.4);
        spawn.update(GameConfig.STEP, world);
        assert spawn.getDistanceTravelled() >= 0;
        spawn.update(GameConfig.STEP, world);
        double nearSpawn = spawn.getDistanceTravelled();
        spawn.knockBack(0.4);
        spawn.update(nearSpawn / GameConfig.KNOCKBACK_SPEED, world);
        assert spawn.getDistanceTravelled() == 0;
        System.out.println("T15 PASS");
    }

    private static void checkSlide(World world, Enemy pushed, Enemy control, double distance) {
        pushed.update(1, world);
        control.update(1, world);
        pushed.knockBack(0.4);
        double duration = distance / GameConfig.KNOCKBACK_SPEED;
        pushed.update(duration / 2, world);
        assert Math.abs(control.getDistanceTravelled() - pushed.getDistanceTravelled() - distance / 2) < 1e-9;
        pushed.knockBack(0.1);
        pushed.update(duration / 2, world);
        assert Math.abs(control.getDistanceTravelled() - pushed.getDistanceTravelled() - distance) < 1e-9;

        control.update(duration, world);
        double gap = distance + control.getSpeed() * duration;
        pushed.update(GameConfig.STEP, world);
        control.update(GameConfig.STEP, world);
        assert Math.abs(control.getDistanceTravelled() - pushed.getDistanceTravelled() - gap) < 1e-9;
    }

    private static void testFusion() throws IOException, GameException {
        World world = new World(MapLoader.load(LEVEL), Collections.emptyList());
        world.getPlayer().earn(1000);
        ArrowTower arrow = (ArrowTower) world.placeTower(TowerType.ARROW, 1, 0);
        Tower partner = world.placeTower(TowerType.ARROW, 2, 0);
        world.upgradeTower(arrow);
        world.upgradeTower(partner);
        world.upgradeTower(partner);
        assert !world.findFusionPartner(arrow).isPresent();
        expectFusionRefused(world, arrow);
        world.upgradeTower(arrow);
        assert world.findFusionPartner(arrow).get() == partner;
        int gold = world.getPlayer().getGold();
        world.fuseTower(arrow);
        assert world.getTowers().size() == 1 && world.getTowerAt(1, 0) == arrow;
        assert world.canPlace(2, 0) && world.getPlayer().getGold() == gold;
        assert arrow.isElite() && arrow.getDamage() == 45 && arrow.getRange() == 4.0;
        expectFusionRefused(world, arrow);
        try {
            world.upgradeTower(arrow);
            assert false : "Expected Elite upgrade to be refused.";
        } catch (InvalidActionException e) {
            assert arrow.isElite() && world.getPlayer().getGold() == gold;
        }
        int refund = world.sellTower(arrow);
        assert refund == 180 && world.getPlayer().getGold() == gold + refund;

        Tower cannon = world.placeTower(TowerType.CANNON, 2, 0);
        Tower other = world.placeTower(TowerType.ARROW, 1, 0);
        world.upgradeTower(other);
        world.upgradeTower(other);
        world.upgradeTower(cannon);
        world.upgradeTower(cannon);
        assert !world.findFusionPartner(other).isPresent();
        expectFusionRefused(world, other);
        System.out.println("T16 PASS");
    }

    private static void expectFusionRefused(World world, Tower tower) {
        int level = tower.getLevel();
        int gold = world.getPlayer().getGold();
        try {
            world.fuseTower(tower);
            assert false : "Expected fusion to be refused.";
        } catch (InvalidActionException e) {
            assert tower.getLevel() == level && world.getPlayer().getGold() == gold;
        }
    }

    private static void testSaveGame() throws IOException, GameException {
        GameMap map = MapLoader.load(LEVEL);
        World original = new World(map, WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        var opening = original.createSaveData();
        original.getPlayer().earn(1000);
        Tower arrow = original.placeTower(TowerType.ARROW, 0, 0);
        Tower partner = original.placeTower(TowerType.ARROW, 1, 0);
        original.upgradeTower(arrow);
        original.upgradeTower(arrow);
        original.upgradeTower(partner);
        original.upgradeTower(partner);
        original.fuseTower(arrow);
        arrow.cycleTargeting();
        Tower cannon = original.placeTower(TowerType.CANNON, 2, 2);
        cannon.cycleTargeting();
        cannon.cycleTargeting();
        original.upgradeTower(cannon);
        original.placeTower(TowerType.ICE, 3, 2);
        original.startNextWave();
        try {
            original.createSaveData();
            assert false : "Expected saving during a wave to be refused.";
        } catch (InvalidActionException e) {
            assert original.getState() == GameState.WAVE;
        }
        finishWave(original);
        File file = File.createTempFile("tower-save-", ".dat");
        file.deleteOnExit();
        SaveGameStore.save(file, original.createSaveData());
        World restored = new World(map, WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        restored.enableAutoStart();
        restored.restore(SaveGameStore.load(file));
        assert restored.getSecondsToNextWave() == GameConfig.NEXT_WAVE_DELAY;
        checkSavedWorld(original, restored);
        original.startNextWave();
        restored.startNextWave();
        finishWave(original);
        finishWave(restored);
        checkSavedWorld(original, restored);
        restored.restore(opening);
        restored.update(GameConfig.NEXT_WAVE_DELAY);
        assert restored.getCurrentWave() == 0 && restored.getSecondsToNextWave() == Double.POSITIVE_INFINITY;
        System.out.println("T17 PASS");
    }

    private static void finishWave(World world) {
        while (world.getState() == GameState.WAVE) {
            world.update(GameConfig.STEP);
        }
        assert world.getState() == GameState.BUILD;
    }

    private static void checkSavedWorld(World original, World restored) {
        assert original.getCurrentWave() == restored.getCurrentWave();
        assert original.getPlayer().getGold() == restored.getPlayer().getGold();
        assert original.getPlayer().getLives() == restored.getPlayer().getLives();
        assert original.getPlayer().getScore() == restored.getPlayer().getScore();
        assert original.getStats().getKills() == restored.getStats().getKills();
        assert original.getStats().getEscaped() == restored.getStats().getEscaped();
        assert original.getStats().getWavesCleared() == restored.getStats().getWavesCleared();
        assert original.getTowers().size() == restored.getTowers().size();
        for (int i = 0; i < original.getTowers().size(); i++) {
            Tower a = original.getTowers().get(i);
            Tower b = restored.getTowers().get(i);
            assert a.getType() == b.getType() && a.getLevel() == b.getLevel();
            assert a.getCol() == b.getCol() && a.getRow() == b.getRow();
            assert a.getTargeting() == b.getTargeting() && a.getSellValue() == b.getSellValue();
            assert a.snapshot().getCooldown() == b.snapshot().getCooldown();
        }
    }

    private static void testHighScores() throws IOException, ConfigFormatException {
        File directory = File.createTempFile("tower-scores-", ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Cannot create temporary directory " + directory);
        }
        directory.deleteOnExit();
        File file = new File(directory, "scores.txt");
        file.deleteOnExit();
        HighScoreStore store = new HighScoreStore(file);
        assert store.load().isEmpty();
        int[] scores = {30, 90, 20, 100, 50, 70, 90, 10, 60, 40, 80, 90};
        int[] expected = {3, 1, 6, 11, 10, 5, 8, 4, 9, 0};
        List<ScoreEntry> best = Collections.emptyList();
        for (int i = 0; i < scores.length; i++) {
            best = store.add(new ScoreEntry("Player " + i, scores[i], i, "2026-12-02"));
        }
        List<ScoreEntry> reloaded = new HighScoreStore(file).load();
        assert best.size() == 10 && reloaded.size() == 10;
        for (int i = 0; i < expected.length; i++) {
            int index = expected[i];
            ScoreEntry entry = reloaded.get(i);
            assert best.get(i).getName().equals("Player " + index);
            assert entry.getName().equals(best.get(i).getName()) && entry.getScore() == scores[index];
            assert entry.getWavesCleared() == index && entry.getDate().equals("2026-12-02");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Player, 20, 1, 2026-12-02\nbroken\n");
        }
        try {
            store.load();
            assert false : "Expected a score format error.";
        } catch (ConfigFormatException e) {
            assert e.getLine() == 2 && e.getFileName().equals(file.getName());
        }
        System.out.println("T18 PASS");
    }

    private static final class TestModifier extends Modifier {
        /** Returns the tower damage under these rules. */
        @Override
        public int towerDamage(TowerType type, int damage) {
            return damage * 2;
        }

        /** Returns the tower range under these rules. */
        @Override
        public double towerRange(TowerType type, double range) {
            return range + 1;
        }

        /** Returns the time between attacks under these rules. */
        @Override
        public double towerInterval(TowerType type, double interval) {
            return interval / 2;
        }

        /** Returns the tower build price under these rules. */
        @Override
        public int buildCost(TowerType type, int cost) {
            return cost - 10;
        }

        /** Returns the tower upgrade price under these rules. */
        @Override
        public int upgradeCost(TowerType type, int cost) {
            return cost / 2;
        }

        /** Returns the percentage refunded on sale under these rules. */
        @Override
        public int sellPercent(int percent) {
            return 100;
        }

        /** Returns the gold for defeating an enemy under these rules. */
        @Override
        public int killReward(int reward) {
            return reward * 2;
        }

        /** Returns the gold for clearing a wave under these rules. */
        @Override
        public int waveBonus(int bonus, int goldBeforeBonus) {
            return bonus + 7;
        }

        /** Returns the enemy maximum health multiplier under these rules. */
        @Override
        public double enemyHp(double factor) {
            return factor * 1.5;
        }

        /** Returns the enemy movement speed multiplier under these rules. */
        @Override
        public double enemySpeed(double factor) {
            return factor * 2;
        }
    }

    private static void testModifiers() throws IOException, GameException {
        GameMap map = MapLoader.load(LEVEL);
        Modifier modifier = new TestModifier();
        World world = new World(map, WaveLoader.load(new File(GameConfig.WAVE_FILE)), modifier, 500, 7, 5);
        TowerType arrow = TowerType.ARROW;
        assert world.getPlayer().getGold() == 500 && world.getPlayer().getLives() == 7;
        assert world.getBuildCost(arrow) == 40 && world.getBuildRange(arrow) == 4.0;

        ArrowTower tower = (ArrowTower) world.placeTower(arrow, 0, 0);
        assert world.getPlayer().getGold() == 460;
        assert tower.getRange() == 4.0 && tower.getInterval() == 0.2 && tower.getDamage() == 20;
        assert tower.getUpgradeCost() == 20 && tower.getSellValue() == 40;
        world.upgradeTower(tower);
        assert world.getPlayer().getGold() == 440 && tower.getSellValue() == 60;

        Enemy grunt = new EnemyFactory(map.getRoute(), modifier, 5).create(EnemyType.GRUNT, 1);
        assert grunt.getMaxHp() == 180 && grunt.getSpeed() == 3.0;
        world.addEnemy(grunt);
        world.damageEnemy(grunt, grunt.getMaxHp());
        assert world.getPlayer().getGold() == 450 && world.getPlayer().getScore() == 50;

        ModifierSet pair = new ModifierSet(List.of(new TestModifier(), new TestModifier()));
        assert pair.towerDamage(arrow, 10) == 40 && pair.buildCost(arrow, 50) == 30;
        assert Modifier.NONE.towerDamage(arrow, 10) == 10;
        assert Modifier.NONE.enemySpeed(1.5) == 1.5;
        assert Modifier.NONE.waveBonus(20, 100) == 20;
        System.out.println("T20 PASS");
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
        System.out.println("T19 PASS");
    }

    private static void testBadWaves() throws IOException {
        checkBadWave("# group\n1, DRAGON, 1, 0, 0", 2);
        checkBadWave("# group\n1, GRUNT, 1, 0, 0\n\n2, TANK, many, 1, 0", 4);
        System.out.println("T13 PASS");
    }

    private static void checkBadWave(String contents, int expectedLine) throws IOException {
        File file = File.createTempFile("bad-wave-", ".txt");
        file.deleteOnExit();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(contents);
        }
        try {
            WaveLoader.load(file);
            assert false : "Expected a wave format error.";
        } catch (ConfigFormatException e) {
            assert e.getLine() == expectedLine && e.getFileName().equals(file.getName()) : e.getMessage();
        }
    }
}
