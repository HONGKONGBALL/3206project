/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Lays out, draws and hit-tests tower choices beside a selected tile.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** A row of build options on the map, owned by the event dispatch thread. */
final class BuildMenu {
    private static final int TILE = GameConfig.TILE_SIZE;
    private static final int RADIUS = 22;
    private static final int SPACING = 54;
    private static final int MARGIN = 27;
    private static final long OPEN_NANOS = 120_000_000L;
    private static final TowerType[] TYPES = TowerType.values();
    private Point tile;
    private TowerType hovered;
    private long openedAt;

    void open(Point selectedTile) {
        tile = selectedTile;
        hovered = null;
        openedAt = System.nanoTime();
    }

    void close() {
        tile = null;
        hovered = null;
    }

    Point getTile() {
        return tile;
    }

    private Point center(TowerType type) {
        int span = (TYPES.length - 1) * SPACING;
        int first = tile.x * TILE + TILE / 2 - span / 2;
        first = Math.max(MARGIN, Math.min(first, GameConfig.MAP_COLS * TILE - MARGIN - span));
        int y = tile.y * TILE - MARGIN;
        if (y < MARGIN) {
            y = (tile.y + 1) * TILE + MARGIN;
        }
        return new Point(first + type.ordinal() * SPACING, y);
    }

    private double optionScale(TowerType type) {
        double progress = Math.min(1.0, (System.nanoTime() - openedAt) / (double) OPEN_NANOS);
        double growth = 0.6 + 0.4 * progress;
        return type == hovered ? growth * 1.1 : growth;
    }

    TowerType optionAt(Point pixel) {
        if (tile != null && pixel != null) {
            for (TowerType type : TYPES) {
                if (center(type).distance(pixel) <= RADIUS * optionScale(type)) {
                    return type;
                }
            }
        }
        return null;
    }

    void updateHover(Point pixel) {
        hovered = optionAt(pixel);
    }

    void draw(Graphics2D g, int gold) {
        if (tile == null) {
            return;
        }
        int x = tile.x * TILE;
        int y = tile.y * TILE;
        g.setStroke(new BasicStroke(2f));
        if (hovered != null) {
            int radius = (int) Math.round(hovered.getRange() * TILE);
            int left = x + TILE / 2 - radius;
            int top = y + TILE / 2 - radius;
            g.setColor(new Color(0, 160, 60, 45));
            g.fillOval(left, top, 2 * radius, 2 * radius);
            g.setColor(new Color(0, 110, 35));
            g.drawOval(left, top, 2 * radius, 2 * radius);
        }
        g.setColor(Color.WHITE);
        g.drawRect(x + 1, y + 1, TILE - 2, TILE - 2);
        for (TowerType type : TYPES) {
            drawOption(g, type, gold >= type.getCost());
        }
    }

    private void drawOption(Graphics2D graphics, TowerType type, boolean affordable) {
        Graphics2D g = (Graphics2D) graphics.create();
        Point center = center(type);
        g.translate(center.x, center.y);
        double scale = optionScale(type);
        g.scale(scale, scale);
        g.setColor(new Color(28, 35, 33, 228));
        g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        Sprite.TOWER_BASE.draw(g, 0, -3.0 / TILE, 0, 0.52);
        type.getTurretSprite().draw(g, 0, -3.0 / TILE, 0, 0.52);
        if (!affordable) {
            g.setColor(new Color(15, 18, 18, 145));
            g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        }
        g.setColor(type == hovered ? Color.WHITE : Color.LIGHT_GRAY);
        g.setStroke(new BasicStroke(type == hovered ? 2.5f : 1.5f));
        g.drawOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 10f));
        g.drawString(Integer.toString(type.ordinal() + 1), -15, -6);
        String cost = type.getCost() + "g";
        g.setColor(affordable ? Color.WHITE : new Color(255, 130, 130));
        g.drawString(cost, -g.getFontMetrics().stringWidth(cost) / 2, 16);
        g.dispose();
    }
}
