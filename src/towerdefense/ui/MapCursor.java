/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Tracks keyboard selection on the climb battlefield.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import towerdefense.core.GameConfig;
import towerdefense.map.GameMap;

/** The tile selected for map navigation. */
final class MapCursor {
    private Point tile;

    private final GameMap map;

    MapCursor(GameMap map) {
        this.map = map;
        select(map.getRoute().getTile(0));
    }

    void select(Point cell) { tile = new Point(cell); }

    Point tile() { return new Point(tile); }

    boolean move(int key) {
        if (key == KeyEvent.VK_LEFT) tile.x = Math.max(0, tile.x - 1);
        else if (key == KeyEvent.VK_RIGHT) tile.x = Math.min(map.cols() - 1, tile.x + 1);
        else if (key == KeyEvent.VK_UP) tile.y = Math.max(0, tile.y - 1);
        else if (key == KeyEvent.VK_DOWN) tile.y = Math.min(map.rows() - 1, tile.y + 1);
        else return false;
        return true;
    }

    void draw(Graphics2D g) {
        int size = GameConfig.TILE_SIZE;
        g.setColor(Color.BLACK);
        g.drawRect(tile.x * size + 1, tile.y * size + 1, size - 3, size - 3);
        g.setColor(Color.YELLOW);
        g.drawRect(tile.x * size + 2, tile.y * size + 2, size - 5, size - 5);
    }
}
