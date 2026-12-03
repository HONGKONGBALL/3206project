/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shares the layout, hit-testing and drawing of map menus.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import towerdefense.core.GameConfig;

/** Shared drawing and pointer handling for a row of map actions. */
abstract class MapMenu<E extends Enum<E>> {
    static final int TILE = GameConfig.TILE_SIZE;
    private Point tile;
    private E focused;
    void open(Point selectedTile) {
        tile = selectedTile;
        focused = null;
    }

    void close() {
        tile = null;
        focused = null;
    }

    Point getTile() {
        return tile;
    }

    void focus(E option) { focused = option; }

    E focus() { return focused; }

    E displayed(Point pointer) {
        E mouse = optionAt(pointer);
        return mouse == null ? focused : mouse;
    }

    abstract E optionAt(Point pixel);

    void drawRange(Graphics2D g, double range, boolean preview) {
        int radius = (int) Math.round(range * TILE);
        int left = tile.x * TILE + TILE / 2 - radius;
        int top = tile.y * TILE + TILE / 2 - radius;
        g.setColor(preview ? new Color(185, 252, 181, 28) : new Color(0, 160, 60, 45));
        g.fillOval(left, top, 2 * radius, 2 * radius);
        g.setColor(preview ? new Color(206, 255, 204) : new Color(0, 110, 35));
        g.drawOval(left, top, 2 * radius, 2 * radius);
    }

}
