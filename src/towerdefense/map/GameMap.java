/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores the level's terrain and renders its tiles, grid and endpoints.
 */
package towerdefense.map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.entity.Renderable;
import towerdefense.entity.Sprite;

/** The terrain and ordered walking lanes of a loaded level. */
public final class GameMap implements Renderable {
    private static final Color GRID = new Color(0, 0, 0, 32);
    private static final Sprite[] BLOCKED = {Sprite.BLOCKED_0, Sprite.BLOCKED_1, Sprite.BLOCKED_2};
    private TileType[][] tiles;
    private List<PathRoute> lanes;
    private final boolean declaredLanes;
    private BufferedImage background;
    private BufferedImage foreground;
    private final LayerCache paintedLayer = new LayerCache(true);
    private final LayerCache tiledLayer = new LayerCache();
    private final LayerCache foregroundLayer = new LayerCache();

    /** Copies the validated terrain rows and stores their traced route. */
    public GameMap(TileType[][] tiles, PathRoute route) {
        this(tiles, List.of(route), false);
    }

    /** Copies the terrain and its lanes in file order. */
    public GameMap(TileType[][] tiles, List<PathRoute> lanes) {
        this(tiles, lanes, true);
    }

    private GameMap(TileType[][] tiles, List<PathRoute> lanes, boolean declaredLanes) {
        this.declaredLanes = declaredLanes;
        this.tiles = new TileType[tiles.length][];
        for (int row = 0; row < tiles.length; row++) {
            this.tiles[row] = tiles[row].clone();
        }
        this.lanes = List.copyOf(lanes);
    }

    private List<Trap> traps = List.of();

    /** Stores the traps belonging to a validated phase. */
    public GameMap(TileType[][] tiles, List<PathRoute> lanes, List<Trap> traps) {
        this(tiles, lanes);
        this.traps = List.copyOf(traps);
    }

    /** Returns the traps in map order. */
    public List<Trap> traps() { return traps; }

    private GameMap second;
    private int phaseWave;

    /** Stores the validated terrain and lanes for the later wave. */
    public void setSecondPhase(int wave, GameMap map) {
        phaseWave = wave;
        second = map;
    }

    /** Returns the wave that opens the second phase, or zero on a single-phase map. */
    public int phaseWave() { return phaseWave; }

    /** Assigns the later phase painting. */
    public void setSecondBackground(BufferedImage image) { second.background = image; }

    /** Creates independent phase state for a battle on this map. */
    public GameMap forBattle() {
        if (second == null) return this;
        GameMap copy = new GameMap(tiles, lanes, declaredLanes);
        copy.setSecondPhase(phaseWave, second);
        copy.traps = traps.stream().map(Trap::fresh).toList();
        copy.background = background;
        copy.foreground = foreground;
        return copy;
    }

    /** Opens the second phase and its optional painting. */
    public void switchPhase() {
        traps = second.traps.stream().map(Trap::fresh).toList();
        tiles = second.tiles;
        lanes = second.lanes;
        if (second.background != null) background = second.background;
        paintedLayer.invalidate();
        tiledLayer.invalidate();
    }

    /** Returns the terrain width in tiles. */
    public int cols() { return tiles[0].length; }

    /** Returns the terrain height in tiles. */
    public int rows() { return tiles.length; }

    /** Returns the scale from battlefield drawing units to screen pixels. */
    public double scale() { return Math.min(1, (double) GameConfig.MAP_COLS / cols()); }

    /** Returns the displayed width of one tile. */
    public double tilePixels() { return GameConfig.TILE_SIZE * scale(); }

    /** Returns the terrain at a zero-based column and row. */
    public TileType getTile(int col, int row) {
        return tiles[row][col];
    }

    /** Returns the walking route for this level. */
    public PathRoute getRoute() {
        return lanes.get(0);
    }

    /** Returns every lane in file order. */
    public List<PathRoute> getLanes() {
        return lanes;
    }

    /** Reports whether the file explicitly declares its lanes. */
    public boolean hasDeclaredLanes() {
        return declaredLanes;
    }

    /** Sets the painted terrain for this level. */
    public void setBackground(BufferedImage background) {
        this.background = background;
        paintedLayer.invalidate();
        tiledLayer.invalidate();
    }

    /** Sets the painting drawn in front of enemies. */
    public void setForeground(BufferedImage foreground) {
        this.foreground = foreground;
        foregroundLayer.invalidate();
    }

    /** Draws the foreground over the map when a painting is present. */
    public void renderForeground(Graphics2D g) {
        if (foreground == null) return;
        int width = tiles[0].length * GameConfig.TILE_SIZE;
        int height = tiles.length * GameConfig.TILE_SIZE;
        foregroundLayer.draw(g, 0, 0, width, height, layer -> layer.drawImage(foreground, 0, 0, width, height, null));
    }

    /** Draws the terrain and its faint tile grid from a cached device-resolution copy. */
    @Override
    public void render(Graphics2D g) {
        int size = GameConfig.TILE_SIZE;
        LayerCache layer = background != null && background.getTransparency() == Transparency.OPAQUE
                ? paintedLayer : tiledLayer;
        layer.draw(g, 0, 0, tiles[0].length * size, tiles.length * size, this::renderTerrain);
    }

    private void renderTerrain(Graphics2D g) {
        int size = GameConfig.TILE_SIZE;
        if (background != null) {
            g.drawImage(background, 0, 0, tiles[0].length * size, tiles.length * size, null);
        }
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                if (background == null) {
                    drawTile(g, col, row);
                }
                if (getTile(col, row).isBuildable()) {
                    drawGrid(g, col, row, size);
                }
            }
        }
    }

    private void drawGrid(Graphics2D g, int col, int row, int size) {
        int x = col * size;
        int y = row * size;
        int right = x + size - 1;
        int bottom = y + size - 1;
        g.setColor(GRID);
        g.drawLine(x, y, right, y);
        g.drawLine(x, y, x, bottom);
        if (col + 1 == tiles[row].length || !getTile(col + 1, row).isBuildable()) {
            g.drawLine(right, y, right, bottom);
        }
        if (row + 1 == tiles.length || !getTile(col, row + 1).isBuildable()) {
            g.drawLine(x, bottom, right, bottom);
        }
    }

    private void drawTile(Graphics2D g, int col, int row) {
        terrainAt(col, row).draw(g, col + 0.5, row + 0.5, 0);
        Sprite marker = getTile(col, row).getMarker();
        if (marker != null) {
            marker.draw(g, col + 0.5, row + 0.5, 0);
        }
    }

    private Sprite terrainAt(int col, int row) {
        TileType tile = getTile(col, row);
        if (tile.isWalkable()) {
            return roadAt(col, row);
        }
        if (tile.isBuildable()) {
            return Sprite.GROUND;
        }
        return BLOCKED[(col + row) % BLOCKED.length];
    }

    private Sprite roadAt(int col, int row) {
        boolean north = isWalkable(col, row - 1);
        boolean south = isWalkable(col, row + 1);
        boolean east = isWalkable(col + 1, row);
        boolean west = isWalkable(col - 1, row);
        if (north && east) {
            return Sprite.ROAD_NE;
        }
        if (north && west) {
            return Sprite.ROAD_NW;
        }
        if (south && east) {
            return Sprite.ROAD_ES;
        }
        if (south && west) {
            return Sprite.ROAD_SW;
        }
        if (north || south) {
            return Sprite.ROAD_NS;
        }
        return Sprite.ROAD_EW;
    }

    private boolean isWalkable(int col, int row) {
        return row >= 0 && row < tiles.length && col >= 0 && col < tiles[row].length
                && getTile(col, row).isWalkable();
    }
}
