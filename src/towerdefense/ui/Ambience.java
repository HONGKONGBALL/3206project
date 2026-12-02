/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Paints drifting cloud shadows over the map.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.util.function.LongSupplier;

final class Ambience {
    private static final int[][] CLOUDS = {
        {40, 40, 300, 170, 9}, {420, 250, 380, 210, 6}, {760, 120, 260, 150, 12}
    };
    private final BufferedImage blob = new BufferedImage(256, 160, BufferedImage.TYPE_INT_ARGB);
    private final LongSupplier clock;
    private final long start;

    Ambience(LongSupplier clock) {
        this.clock = clock;
        start = clock.getAsLong();
        Graphics2D g = blob.createGraphics();
        g.scale(blob.getWidth() / 2.0, blob.getHeight() / 2.0);
        g.setPaint(new RadialGradientPaint(1, 1, 1, new float[] {0, 1},
                new Color[] {new Color(0f, 0f, 0f, 0.16f), new Color(0, 0, 0, 0)}));
        g.fillOval(0, 0, 2, 2);
        g.dispose();
    }

    void draw(Graphics2D g, int mapWidth, int mapHeight) {
        double seconds = (clock.getAsLong() - start) / 1_000_000_000.0;
        Shape clip = g.getClip();
        g.clipRect(0, 0, mapWidth, mapHeight);
        for (int[] cloud : CLOUDS) {
            int width = cloud[2];
            int x = (int) ((cloud[0] + cloud[4] * seconds) % (mapWidth + width)) - width;
            g.drawImage(blob, x, cloud[1], width, cloud[3], null);
        }
        g.setClip(clip);
    }
}
