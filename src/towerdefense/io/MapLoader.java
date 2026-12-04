/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reads map dimensions and validates each phase and its walking lanes.
 */
package towerdefense.io;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.map.GameMap;
import towerdefense.map.Trap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Validates terrain and route connectivity while retaining source line numbers. */
public final class MapLoader {
    private final File file;
    private final TileType[][] tiles;
    private final List<Point> entrances = new ArrayList<>();
    private final List<PathRoute> routes = new ArrayList<>();
    private Point base;
    private final int start;

    private MapLoader(File file, int cols, int rows, int start) {
        this.file = file;
        this.start = start;
        tiles = new TileType[rows][cols];
    }

    /** Loads a climb map and requires the explicit lane declarations for this mode. */
    public static GameMap loadClimb(File file) throws IOException, ConfigFormatException {
        List<String> lines;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(GameFiles.open(file), StandardCharsets.UTF_8))) {
            lines = reader.lines().toList();
        }
        int start = 0, cols = GameConfig.MAP_COLS, rows = GameConfig.MAP_ROWS;
        if (!lines.isEmpty() && lines.get(0).startsWith("size:")) {
            String[] size = lines.get(0).substring(5).trim().split("\\s+");
            if (size.length != 2) throw new ConfigFormatException(file.getName(), 1, "Expected size: cols rows.");
            cols = positive(file, size[0], 1);
            rows = positive(file, size[1], 1);
            start++;
            if (lines.size() - start < rows) throw new ConfigFormatException(file.getName(), lines.size() + 1, "Missing map row.");
            if (lines.get(start).length() != cols) throw new ConfigFormatException(file.getName(), start + 1,
                    "Expected " + cols + " columns.");
        }
        MapLoader first = new MapLoader(file, cols, rows, start);
        int next = first.readTerrain(lines);
        GameMap map = new GameMap(first.tiles, first.routes);
        if (next < lines.size()) {
            first.readSecondPhase(lines, next, map);
        }
        return map;
    }

    private void readSecondPhase(List<String> lines, int next, GameMap map) throws ConfigFormatException {
        if (!lines.get(next).startsWith("phase:")) throw error(next - start, "Trap requires phase 2.");
        int wave = positive(file, lines.get(next).substring(6).trim(), next + 1);
        if (wave < 2) throw error(next - start, "Phase must follow the first wave.");
        MapLoader second = new MapLoader(file, map.cols(), map.rows(), next + 1);
        int end = second.readTerrain(lines);
        List<Trap> traps = new ArrayList<>();
        for (; end < lines.size(); end++) {
            String line = lines.get(end);
            int row = end - second.start;
            if (!line.startsWith("trap:")) throw second.error(row, "Expected trap after routes.");
            String[] words = line.substring(5).trim().split("\\s+");
            if (words.length < 2 || !List.of("portcullis", "rune", "oil").contains(words[0]))
                throw second.error(row, "Expected trap kind and cells.");
            List<Point> cells = new ArrayList<>();
            for (int i = 1; i < words.length; i++) {
                Point cell = second.waypoint(words[i], row);
                if (second.tiles[cell.y][cell.x] != TileType.PATH) throw second.error(row, "Trap requires road.");
                cells.add(cell);
            }
            traps.add(new Trap(words[0], cells));
        }
        map.setSecondPhase(wave, new GameMap(second.tiles, second.routes, traps));
    }

    private static int positive(File file, String value, int line) throws ConfigFormatException {
        try {
            int number = Integer.parseInt(value);
            if (number > 0) return number;
        } catch (NumberFormatException ignored) {
            // Report the source line below.
        }
        throw new ConfigFormatException(file.getName(), line, "Expected a positive integer.");
    }

    /** Loads the optional background and foreground paintings for a level. */
    public static void loadPaintings(File directory, File level, GameMap map) throws IOException {
        String name = level.getName();
        String stem = name.substring(0, name.lastIndexOf('.'));
        File background = new File(directory, stem + ".png");
        File foreground = new File(directory, stem + "_front.png");
        if (GameFiles.exists(background)) {
            map.setBackground(readPainting(background, "background"));
        }
        File second = new File(directory, stem + "_2.png");
        if (map.phaseWave() > 0 && GameFiles.exists(second)) map.setSecondBackground(readPainting(second, "background"));
        if (GameFiles.exists(foreground)) {
            map.setForeground(readPainting(foreground, "foreground"));
        }
    }

    private static BufferedImage readPainting(File file, String layer) throws IOException {
        BufferedImage image = GameFiles.readImage(file);
        if (image == null) {
            throw new IOException("Cannot decode " + layer + " " + file);
        }
        return image;
    }

    private int readTerrain(List<String> lines) throws ConfigFormatException {
        for (int row = 0; row < tiles.length; row++) {
            if (start + row >= lines.size()) throw error(row, "Missing map row.");
            readRow(row, lines.get(start + row));
        }
        if (entrances.isEmpty()) throw error(tiles.length - 1, "Missing entrance S.");
        if (base == null) throw error(tiles.length - 1, "Missing base B.");
        Set<List<Point>> lanes = new HashSet<>();
        int next = start + tiles.length;
        while (next < lines.size() && !lines.get(next).startsWith("phase:") && !lines.get(next).startsWith("trap:")) {
            List<Point> path = readRoute(lines.get(next), next - start);
            if (!lanes.add(path)) throw error(next - start, "Duplicate lane.");
            routes.add(new PathRoute(path));
            next++;
        }
        if (routes.isEmpty()) throw error(tiles.length, "Missing route: declaration.");
        checkCoverage();
        return next;
    }

    private void readRow(int row, String line) throws ConfigFormatException {
        if (line.length() != tiles[row].length) {
            throw error(row, "Expected " + tiles[row].length + " columns.");
        }
        for (int col = 0; col < line.length(); col++) {
            char symbol = line.charAt(col);
            TileType tile = TileType.fromSymbol(symbol);
            if (tile == null) {
                throw error(row, "Unknown tile '" + symbol + "'.");
            }
            tiles[row][col] = tile;
            if (tile == TileType.SPAWN) {
                entrances.add(new Point(col, row));
            } else if (tile == TileType.BASE) {
                if (base != null) {
                    throw error(row, "Duplicate base B.");
                }
                base = new Point(col, row);
            }
        }
    }

    private List<Point> readRoute(String line, int row) throws ConfigFormatException {
        if (!line.startsWith("route:")) {
            throw error(row, "Expected a route: line.");
        }
        String[] words = line.substring("route:".length()).trim().split("\\s+");
        if (words.length < 2) {
            throw error(row, "A route needs at least two waypoints.");
        }
        List<Point> path = new ArrayList<>();
        Point current = waypoint(words[0], row);
        if (!entrances.contains(current)) {
            throw error(row, "Route must start on S.");
        }
        path.add(current);
        for (int i = 1; i < words.length; i++) {
            Point end = waypoint(words[i], row);
            int dx = Integer.compare(end.x, current.x);
            int dy = Integer.compare(end.y, current.y);
            if (dx != 0 && dy != 0) {
                throw error(row, "Diagonal route leg.");
            }
            while (!current.equals(end)) {
                current = new Point(current.x + dx, current.y + dy);
                path.add(current);
            }
        }
        if (!current.equals(base)) {
            throw error(row, "Route must end on B.");
        }
        for (Point point : path.subList(1, path.size() - 1)) {
            if (tiles[point.y][point.x] != TileType.PATH) {
                throw error(row, "Interior route tile must be # at " + point.x + "," + point.y);
            }
        }
        return path;
    }

    private Point waypoint(String word, int row) throws ConfigFormatException {
        if (!word.matches("\\(-?[0-9]+,-?[0-9]+\\)")) {
            throw error(row, "Malformed route waypoint " + word);
        }
        String[] coordinate = word.substring(1, word.length() - 1).split(",");
        try {
            int x = Integer.parseInt(coordinate[0]);
            int y = Integer.parseInt(coordinate[1]);
            if (y >= 0 && y < tiles.length && x >= 0 && x < tiles[y].length) {
                return new Point(x, y);
            }
        } catch (NumberFormatException e) {
            throw error(row, "Waypoint outside map: " + word);
        }
        throw error(row, "Waypoint outside map: " + word);
    }

    private void checkCoverage() throws ConfigFormatException {
        boolean[][] covered = new boolean[tiles.length][tiles[0].length];
        for (PathRoute route : routes) {
            for (int i = 0; i < route.getTileCount(); i++) {
                Point point = route.getTile(i);
                covered[point.y][point.x] = true;
            }
        }
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                if (tiles[row][col].isWalkable() && !covered[row][col]) {
                    String reason = tiles[row][col] == TileType.SPAWN ? "Unused entrance S" : "Uncovered road #";
                    throw error(row, reason + " at column " + col);
                }
            }
        }
    }

    private ConfigFormatException error(int row, String reason) {
        return new ConfigFormatException(file.getName(), start + row + 1, reason);
    }
}
