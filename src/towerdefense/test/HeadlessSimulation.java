/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Checks level geometry, map diagnostics and a Grunt's timed escape.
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
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.Grunt;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Repeatable tests that advance the simulation one fixed step at a time. */
public final class HeadlessSimulation {
    private static final File LEVEL = new File(GameConfig.LEVEL_FILE);

    private HeadlessSimulation() {
    }

    /** Runs the milestone tests with Java assertions enabled. */
    public static void main(String[] args) throws IOException, ConfigFormatException {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true;
        if (!assertionsEnabled) {
            System.err.println("Enable assertions with -ea to run HeadlessSimulation.");
            System.exit(1);
        }
        testLevelGeometry();
        testBadMaps();
        testGruntEscape();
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
        assert buildable == 191;
        assert blocked == 15;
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
        World world = new World(map);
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
}
