/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reads a fixed-size map and validates its walking lanes.
 */
package towerdefense.io;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Validates terrain and route connectivity while retaining source line numbers. */
public final class MapLoader {
    private static final int[][] DIRECTIONS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final File file;
    private final TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
    private final List<Point> entrances = new ArrayList<>();
    private final List<PathRoute> routes = new ArrayList<>();
    private Point base;

    private MapLoader(File file) {
        this.file = file;
    }

    /**
     * Loads the grid and its explicit lanes, or traces the road when the grid stands alone.
     * @throws ConfigFormatException if the terrain or route is invalid
     * @throws IOException if the file cannot be opened or read
     */
    public static GameMap load(File file) throws IOException, ConfigFormatException {
        MapLoader loader = new MapLoader(file);
        loader.readTerrain(false);
        if (loader.routes.isEmpty()) {
            if (loader.entrances.size() > 1) throw loader.error(loader.entrances.get(1).y, "Duplicate spawn S.");
            return new GameMap(loader.tiles, loader.traceRoute());
        }
        return new GameMap(loader.tiles, loader.routes);
    }

    /** Loads a climb map and requires the explicit lane declarations for this mode. */
    public static GameMap loadClimb(File file) throws IOException, ConfigFormatException {
        MapLoader loader = new MapLoader(file);
        loader.readTerrain(true);
        if (loader.routes.isEmpty()) throw loader.error(GameConfig.MAP_ROWS, "Missing route: declaration.");
        return new GameMap(loader.tiles, loader.routes);
    }

    /** Loads the optional background and foreground paintings for a level. */
    public static void loadPaintings(File directory, File level, GameMap map) throws IOException {
        String name = level.getName();
        String stem = name.substring(0, name.lastIndexOf('.'));
        File background = new File(directory, stem + ".png");
        File foreground = new File(directory, stem + "_front.png");
        if (background.exists()) {
            map.setBackground(readPainting(background, "background"));
        }
        if (foreground.exists()) {
            map.setForeground(readPainting(foreground, "foreground"));
        }
    }

    private static BufferedImage readPainting(File file, String layer) throws IOException {
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("Cannot decode " + layer + " " + file);
        }
        return image;
    }

    private void readTerrain(boolean climb) throws IOException, ConfigFormatException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            for (int row = 0; row < tiles.length; row++) {
                String line = reader.readLine();
                if (line == null) {
                    throw error(row, "Missing map row.");
                }
                readRow(row, line);
            }
            if (entrances.isEmpty()) {
                throw error(tiles.length - 1, "Missing entrance S.");
            }
            if (base == null) {
                throw error(tiles.length - 1, "Missing base B.");
            }
            Set<List<Point>> lanes = new HashSet<>();
            String line;
            while ((line = reader.readLine()) != null) {
                int row = tiles.length + routes.size();
                List<Point> path = readRoute(line, row);
                if (climb && !lanes.add(path)) throw error(row, "Duplicate lane.");
                routes.add(new PathRoute(path));
            }
        }
        if (!routes.isEmpty()) {
            checkCoverage();
        }
    }

    private void readRow(int row, String line) throws ConfigFormatException {
        if (line.length() != GameConfig.MAP_COLS) {
            throw error(row, "Expected " + GameConfig.MAP_COLS + " columns.");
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
        boolean[][] covered = new boolean[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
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

    private PathRoute traceRoute() throws ConfigFormatException {
        List<Point> route = new ArrayList<>();
        boolean[][] visited = new boolean[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        Point current = entrances.get(0);
        while (true) {
            route.add(current);
            visited[current.y][current.x] = true;
            if (current.equals(base)) {
                break;
            }
            current = nextTile(current, visited);
        }
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                if (tiles[row][col] == TileType.PATH && !visited[row][col]) {
                    throw error(row, "Path tile outside the spawn-to-base route.");
                }
            }
        }
        return new PathRoute(route);
    }

    private Point nextTile(Point current, boolean[][] visited) throws ConfigFormatException {
        Point next = null;
        for (int[] direction : DIRECTIONS) {
            int col = current.x + direction[0];
            int row = current.y + direction[1];
            if (row < 0 || row >= tiles.length || col < 0 || col >= tiles[row].length) {
                continue;
            }
            if (tiles[row][col].isWalkable() && !visited[row][col]) {
                if (next != null) {
                    throw error(current.y, "The path branches here.");
                }
                next = new Point(col, row);
            }
        }
        if (next == null) {
            throw error(current.y, "The path stops before the base.");
        }
        return next;
    }

    private ConfigFormatException error(int row, String reason) {
        return new ConfigFormatException(file.getName(), row + 1, reason);
    }
}
