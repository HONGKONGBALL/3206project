/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws the mastery gems, Standard pennant and frozen tower overlay.
 */
package towerdefense.climb.tower;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import towerdefense.core.GameConfig;
import towerdefense.entity.tower.TowerType;

/** Tile-relative overlays for climb tower states. */
final class TowerMarkers {
    private TowerMarkers() { }

    static void rings(Graphics2D g, ClimbTower tower) {
        if (!tower.canProjectAura()) return;
        if (tower.isChill()) {
            ring(g, tower, tower.getRange(), new Color(110, 211, 255, 105));
        }
        if (tower.isStandard() || tower.getType() == TowerType.WAR_BANNER) {
            ring(g, tower, ClimbAuras.bannerRadius(tower), new Color(253, 194, 71, 110));
        }
    }

    private static void ring(Graphics2D g, ClimbTower tower, double tiles, Color color) {
        int radius = (int) Math.round(tiles * GameConfig.TILE_SIZE);
        int cx = (int) Math.round(tower.getX() * GameConfig.TILE_SIZE);
        int cy = (int) Math.round(tower.getY() * GameConfig.TILE_SIZE);
        g.setColor(color);
        g.drawOval(cx - radius, cy - radius, 2 * radius, 2 * radius);
    }

    static void gem(Graphics2D g, int x, int y, Mastery mastery) {
        Polygon gem = new Polygon(new int[] {x, x + 5, x, x - 5}, new int[] {y - 5, y, y + 4, y}, 4);
        g.setColor(mastery.ordinal() % 2 == 0 ? new Color(255, 202, 56) : new Color(213, 128, 255));
        g.fillPolygon(gem);
        g.setColor(Color.DARK_GRAY);
        g.drawPolygon(gem);
    }

    static void draw(Graphics2D g, ClimbTower tower) {
        int size = GameConfig.TILE_SIZE;
        int x = tower.getCol() * size;
        int y = tower.getRow() * size;
        if (tower.isStandard()) {
            int pole = x + size - 12;
            g.setColor(Color.DARK_GRAY);
            g.drawLine(pole, y + 3, pole, y + 17);
            g.setColor(new Color(255, 192, 51));
            g.fillPolygon(new int[] {pole + 1, pole + 10, pole + 1}, new int[] {y + 3, y + 6, y + 10}, 3);
        }
        if (tower.isFrozen()) {
            g.setColor(new Color(158, 225, 255, 120));
            g.fillRoundRect(x + 2, y + 2, size - 4, size - 4, 9, 9);
            g.setColor(Color.WHITE);
            g.drawRoundRect(x + 2, y + 2, size - 4, size - 4, 9, 9);
        }
    }
}
