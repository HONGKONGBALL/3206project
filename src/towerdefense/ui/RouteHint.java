/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws moving direction markers along the walking route.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.function.LongSupplier;
import towerdefense.core.GameConfig;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

final class RouteHint {
    private static final Color LIGHT = new Color(255, 255, 255, 150);
    private static final Color SHADOW = new Color(0, 0, 0, 70);
    private static final BasicStroke LINE = new BasicStroke(2);
    private static final BasicStroke SHADOW_LINE = new BasicStroke(1);
    private final LongSupplier clock;
    private final long start;

    RouteHint(LongSupplier clock) {
        this.clock = clock;
        start = clock.getAsLong();
    }

    void draw(Graphics2D g, GameMap map) {
        for (PathRoute route : map.getLanes()) {
            drawArrows(g, route);
        }
        if (map.hasDeclaredLanes()) {
            for (int i = 0; i < map.getLanes().size(); i++) {
                PathRoute lane = map.getLanes().get(i);
                int index = 0;
                while (index + 1 < lane.getTileCount() && shared(map, lane, index)) {
                    index++;
                }
                Point2D.Double p = lane.positionAt(index);
                String label = "Lane " + (i + 1);
                int x = (int) (p.x * GameConfig.TILE_SIZE) - g.getFontMetrics().stringWidth(label) / 2;
                int y = (int) (p.y * GameConfig.TILE_SIZE);
                g.setColor(Color.BLACK);
                g.drawString(label, x + 1, y + 1);
                g.setColor(Color.WHITE);
                g.drawString(label, x, y);
            }
        }
    }

    private boolean shared(GameMap map, PathRoute lane, int index) {
        for (PathRoute other : map.getLanes()) {
            if (other != lane && index < other.getTileCount() && other.getTile(index).equals(lane.getTile(index))) {
                return true;
            }
        }
        return false;
    }

    private void drawArrows(Graphics2D graphics, PathRoute route) {
        double phase = ((clock.getAsLong() - start) / 1_000_000_000.0 * 1.5) % 1;
        Graphics2D g = (Graphics2D) graphics.create();
        AffineTransform original = g.getTransform();
        for (double d = 1 + phase; d <= route.getLength() - 1; d++) {
            Point2D.Double point = route.positionAt(d);
            g.translate(point.x * GameConfig.TILE_SIZE, point.y * GameConfig.TILE_SIZE);
            AffineTransform centre = g.getTransform();
            g.translate(1, 1);
            g.rotate(route.headingAt(d));
            g.setColor(SHADOW);
            g.setStroke(SHADOW_LINE);
            drawChevron(g);
            g.setTransform(centre);
            g.rotate(route.headingAt(d));
            g.setColor(LIGHT);
            g.setStroke(LINE);
            drawChevron(g);
            g.setTransform(original);
        }
        g.dispose();
    }

    private void drawChevron(Graphics2D g) {
        g.drawLine(-5, -6, 5, 0);
        g.drawLine(5, 0, -5, 6);
    }
}
