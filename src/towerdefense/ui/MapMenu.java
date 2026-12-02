/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shares the layout, hit-testing and drawing of map menus.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.List;
import java.util.function.LongSupplier;
import towerdefense.core.GameConfig;

/** Shared drawing and pointer handling for a row of map actions. */
abstract class MapMenu<E extends Enum<E>> {
    private static final int TILE = GameConfig.TILE_SIZE;
    private static final int RADIUS = 22;
    private static final int SPACING = 54;
    private static final int MARGIN = 27;
    private static final long OPEN_NANOS = 120_000_000L;
    private final List<E> options;
    private final int columns;
    private Point tile;
    private E hovered;
    private E focused;
    private final LongSupplier clock;
    private long openedAt;

    MapMenu(E[] options) {
        this(options, options.length, System::nanoTime);
    }

    MapMenu(E[] options, int maxColumns, LongSupplier clock) {
        this.clock = clock;
        this.options = List.of(options);
        columns = Math.min(maxColumns, options.length);
    }

    void open(Point selectedTile) {
        tile = selectedTile;
        hovered = null;
        focused = null;
        openedAt = clock.getAsLong();
    }

    void close() {
        tile = null;
        hovered = null;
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

    private Point center(E option) {
        int index = options.indexOf(option);
        int span = (columns - 1) * SPACING;
        int height = ((options.size() - 1) / columns) * SPACING;
        int first = tile.x * TILE + TILE / 2 - span / 2;
        first = Math.max(MARGIN, Math.min(first, GameConfig.MAP_COLS * TILE - MARGIN - span));
        int y = tile.y * TILE - MARGIN - height;
        if (y < MARGIN) {
            y = (tile.y + 1) * TILE + MARGIN;
        }
        y = Math.max(MARGIN, Math.min(y, GameConfig.MAP_ROWS * TILE - MARGIN - height));
        return new Point(first + index % columns * SPACING, y + index / columns * SPACING);
    }

    private double optionScale(E option) {
        double progress = Math.min(1.0, (clock.getAsLong() - openedAt) / (double) OPEN_NANOS);
        return (0.6 + 0.4 * progress) * (option == hovered ? 1.1 : 1.0);
    }

    E optionAt(Point pixel) {
        if (tile != null && pixel != null) {
            for (E option : options) {
                if (center(option).distance(pixel) <= RADIUS * optionScale(option)) {
                    return option;
                }
            }
        }
        return null;
    }

    void draw(Graphics2D g, int gold, Point pointer) {
        if (tile == null) {
            return;
        }
        hovered = displayed(pointer);
        g.setStroke(new BasicStroke(2f));
        drawRanges(g, hovered);
        g.setColor(Color.WHITE);
        g.drawRect(tile.x * TILE + 1, tile.y * TILE + 1, TILE - 2, TILE - 2);
        for (E option : options) {
            drawDisc(g, option, gold);
        }
    }

    void drawRange(Graphics2D g, double range, boolean preview) {
        int radius = (int) Math.round(range * TILE);
        int left = tile.x * TILE + TILE / 2 - radius;
        int top = tile.y * TILE + TILE / 2 - radius;
        g.setColor(preview ? new Color(185, 252, 181, 28) : new Color(0, 160, 60, 45));
        g.fillOval(left, top, 2 * radius, 2 * radius);
        g.setColor(preview ? new Color(206, 255, 204) : new Color(0, 110, 35));
        g.drawOval(left, top, 2 * radius, 2 * radius);
    }

    private void drawDisc(Graphics2D graphics, E option, int gold) {
        Graphics2D g = (Graphics2D) graphics.create();
        Point center = center(option);
        g.translate(center.x, center.y);
        double scale = optionScale(option);
        g.scale(scale, scale);
        g.setColor(new Color(28, 35, 33, 228));
        g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        g.setColor(Color.WHITE);
        drawIcon(g, option);
        boolean locked = isLocked(option);
        boolean affordable = gold >= cost(option);
        if (locked || !affordable) {
            g.setColor(new Color(15, 18, 18, 145));
            g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        }
        g.setColor(option == hovered ? Color.WHITE : Color.LIGHT_GRAY);
        g.setStroke(new BasicStroke(option == hovered ? 2.5f : 1.5f));
        g.drawOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 10f));
        g.drawString(keyLabel(option), -15, -6);
        if (locked) {
            g.drawArc(5, -6, 7, 10, 0, 180);
            g.fillRoundRect(3, -2, 11, 8, 2, 2);
        }
        g.setColor(affordable ? Color.WHITE : new Color(255, 130, 130));
        String label = caption(option);
        if (g.getFontMetrics().stringWidth(label) > 34) {
            g.setFont(g.getFont().deriveFont(8f));
        }
        g.drawString(label, -g.getFontMetrics().stringWidth(label) / 2, 15);
        g.dispose();
    }

    boolean isLocked(E option) {
        return false;
    }

    abstract void drawRanges(Graphics2D g, E hovered);
    abstract void drawIcon(Graphics2D g, E option);
    abstract String keyLabel(E option);
    abstract String caption(E option);
    abstract int cost(E option);
}
