/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks the seven maps' build sites against their expanded lanes.
 */
package towerdefense.test;

import java.awt.Point;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

/** Recomputes the design's near and double-coverage counts directly from each loaded map. */
final class MapCoverageChecks {
    private MapCoverageChecks() { }

    static void run() throws Exception {
        String[] files = {"mill_stream", "old_crossroads", "frozen_lake", "twin_passes",
                "lava_switchback", "caldera_fork", "spire_gate"};
        int[][] totals = {{132,131,72},{112,86,31},{65,65,50},{89,89,16},{89,78,11},{85,73,22},{102,77,44}};
        for (int i = 0; i < files.length; i++) {
            GameMap map = MapLoader.load(new File("data/maps/climb", files[i] + ".txt"));
            int[] actual = count(map);
            assert Arrays.equals(actual, totals[i]) : files[i] + " " + Arrays.toString(actual);
        }
        modeBoundary();
        System.out.println("C85 PASS");
    }

    private static void modeBoundary() throws Exception {
        assert MapLoader.load(new File("data/maps/level1.txt")).getLanes().size() == 1;
        Path source = Path.of("data/maps/climb/mill_stream.txt");
        List<String> valid = Files.readAllLines(source);
        Path file = Files.createTempFile("climb-route-", ".txt");
        try {
            rejected(file, valid.subList(0, 12), "Missing route");
            valid.set(0, valid.get(0).replaceFirst("\\.", "S"));
            rejected(file, valid, "Unused entrance");
        } finally {
            Files.delete(file);
        }
    }

    private static void rejected(Path file, List<String> rows, String reason) throws Exception {
        Files.write(file, rows);
        try {
            MapLoader.loadClimb(file.toFile());
            throw new AssertionError(reason);
        } catch (ConfigFormatException e) {
            assert e.getMessage().contains(file.getFileName().toString()) && e.getMessage().contains(reason);
        }
    }

    private static int[] count(GameMap map) {
        int[] totals = new int[3];
        for (int y = 0; y < GameConfig.MAP_ROWS; y++) {
            for (int x = 0; x < GameConfig.MAP_COLS; x++) {
                if (map.getTile(x, y).isBuildable()) {
                    totals[0]++;
                    Point site = new Point(x, y);
                    if (covers(map, site, 2)) totals[1]++;
                    if (doubleSite(map.getLanes(), site)) totals[2]++;
                }
            }
        }
        return totals;
    }

    private static boolean covers(GameMap map, Point site, double radius) {
        for (PathRoute lane : map.getLanes()) {
            for (int i = 0; i < lane.getTileCount(); i++) {
                if (site.distance(lane.getTile(i)) <= radius) return true;
            }
        }
        return false;
    }

    private static boolean doubleSite(List<PathRoute> lanes, Point site) {
        Set<Point> all = new HashSet<>();
        Set<Point> shared = new HashSet<>();
        for (PathRoute lane : lanes) {
            for (int i = 0; i < lane.getTileCount(); i++) {
                Point cell = lane.getTile(i);
                if (!all.add(cell)) shared.add(cell);
            }
        }
        int exclusiveLanes = 0;
        for (PathRoute lane : lanes) {
            int previous = -1;
            boolean exclusive = false;
            for (int i = 0; i < lane.getTileCount(); i++) {
                Point cell = lane.getTile(i);
                if (site.distance(cell) > 3.5) continue;
                if (previous >= 0 && i - previous >= 6) return true;
                previous = i;
                exclusive |= !shared.contains(cell);
            }
            if (exclusive) exclusiveLanes++;
        }
        return exclusiveLanes >= 2;
    }
}
