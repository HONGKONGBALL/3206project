/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores the level's terrain and renders its tiles, grid and endpoints.
 */
package towerdefense.map;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import towerdefense.core.GameConfig;
import towerdefense.entity.Renderable;

/** The terrain and walking route of a loaded level. */
public final class GameMap implements Renderable {
    private static final Color GRID = new Color(0, 0, 0, 32);
    private final TileType[][] tiles;
    private final PathRoute route;

    /** Copies the validated terrain rows and stores their traced route. */
    public GameMap(TileType[][] tiles, PathRoute route) {
        this.tiles = new TileType[tiles.length][];
        for (int row = 0; row < tiles.length; row++) {
            this.tiles[row] = tiles[row].clone();
        }
        this.route = route;
    }

    /** Returns the terrain at a zero-based column and row. */
    public TileType getTile(int col, int row) {
        return tiles[row][col];
    }

    /** Returns the walking route for this level. */
    public PathRoute getRoute() {
        return route;
    }

    /** Draws the terrain, grid and endpoint letters. */
    @Override
    public void render(Graphics2D g) {
        int size = GameConfig.TILE_SIZE;
        FontMetrics font = g.getFontMetrics();
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                TileType tile = getTile(col, row);
                int x = col * size;
                int y = row * size;
                g.setColor(tile.getColor());
                g.fillRect(x, y, size, size);
                g.setColor(GRID);
                g.drawLine(x, y, x + size - 1, y);
                g.drawLine(x, y, x, y + size - 1);
                String label = tile.getLabel();
                if (!label.isEmpty()) {
                    g.setColor(Color.WHITE);
                    g.drawString(label, x + (size - font.stringWidth(label)) / 2,
                            y + (size - font.getHeight()) / 2 + font.getAscent());
                }
            }
        }
    }
}
