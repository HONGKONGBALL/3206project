/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reads a fixed-size map and traces its unique walking route.
 */
package towerdefense.io;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
    private Point spawn;
    private Point base;

    private MapLoader(File file) {
        this.file = file;
    }

    /**
     * Loads a level. A short file reports the first missing row, and a long file
     * reports the first extra row. A missing endpoint reports the last required row.
     * @throws ConfigFormatException if the terrain or route is invalid
     * @throws IOException if the file cannot be opened or read
     */
    public static GameMap load(File file) throws IOException, ConfigFormatException {
        MapLoader loader = new MapLoader(file);
        loader.readTerrain();
        return new GameMap(loader.tiles, loader.traceRoute());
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

    private void readTerrain() throws IOException, ConfigFormatException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            for (int row = 0; row < tiles.length; row++) {
                String line = reader.readLine();
                if (line == null) {
                    throw error(row, "Missing map row.");
                }
                readRow(row, line);
            }
            if (reader.readLine() != null) {
                throw error(tiles.length, "Unexpected extra map row.");
            }
        }
        if (spawn == null || base == null) {
            throw error(tiles.length - 1, "The map requires one S and one B.");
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
                if (spawn != null) {
                    throw error(row, "Duplicate spawn S.");
                }
                spawn = new Point(col, row);
            } else if (tile == TileType.BASE) {
                if (base != null) {
                    throw error(row, "Duplicate base B.");
                }
                base = new Point(col, row);
            }
        }
    }

    private PathRoute traceRoute() throws ConfigFormatException {
        List<Point> route = new ArrayList<>();
        boolean[][] visited = new boolean[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        Point current = spawn;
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
