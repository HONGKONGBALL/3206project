/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Marks a Champion and the Wraith's return to its solid form.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.climb.enemy.Wraith;
import towerdefense.core.GameConfig;
import towerdefense.entity.enemy.Enemy;

/** Small state marks that contrast against each biome's road painting. */
final class ClimbActorMarks {
    private static final Color ETHEREAL = new Color(206, 176, 255);
    private static final Color EDGE = new Color(57, 40, 85);
    private static final Color GOLD = new Color(255, 210, 73);
    private static final int HALO_RADIUS = GameConfig.TILE_SIZE / 3;

    private ClimbActorMarks() { }

    static void draw(Graphics2D g, Enemy enemy, int columns) {
        enemy.render(g, columns);
        int x = (int) Math.round(enemy.getX() * GameConfig.TILE_SIZE);
        int y = (int) Math.round(enemy.getY() * GameConfig.TILE_SIZE);
        if (enemy.isChampion()) crown(g, x, y - GameConfig.TILE_SIZE / 3);
        if (enemy instanceof Wraith && !enemy.isTargetable()) {
            int r = HALO_RADIUS;
            g.setColor(EDGE);
            g.drawArc(x - r, y + r / 3 + 1, 2 * r, r / 2, 195, 150);
            g.setColor(ETHEREAL);
            g.drawArc(x - r, y + r / 3, 2 * r, r / 2, 195, 150);
            double progress = ((Wraith) enemy).getShimmerProgress();
            if (progress > 0) {
                int spread = (int) Math.round(r * progress);
                star(g, x + r, y - spread, 4);
                star(g, x - r + 2, y - r + spread, 3);
            }
        }
    }

    private static void crown(Graphics2D g, int x, int y) {
        int[] xs = {x - 5, x - 5, x - 2, x, x + 2, x + 5, x + 5};
        int[] ys = {y, y - 5, y - 3, y - 6, y - 3, y - 5, y};
        g.setColor(GOLD);
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(EDGE);
        g.drawPolygon(xs, ys, xs.length);
    }

    private static void star(Graphics2D g, int x, int y, int radius) {
        g.setColor(EDGE);
        g.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
        g.setColor(Color.WHITE);
        g.drawLine(x - radius, y, x + radius, y);
        g.drawLine(x, y - radius, x, y + radius);
    }
}
