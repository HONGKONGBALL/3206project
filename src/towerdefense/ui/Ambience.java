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
import towerdefense.map.LayerCache;

final class Ambience {
    private static final int[][] CLOUDS = {
        {40, 40, 300, 170, 9}, {420, 250, 380, 210, 6}, {760, 120, 260, 150, 12}
    };
    private final BufferedImage blob = new BufferedImage(256, 160, BufferedImage.TYPE_INT_ARGB);
    private final LayerCache[] shadows = new LayerCache[CLOUDS.length];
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
        for (int i = 0; i < shadows.length; i++) shadows[i] = new LayerCache();
    }

    void draw(Graphics2D g, int mapWidth, int mapHeight) {
        double seconds = (clock.getAsLong() - start) / 1_000_000_000.0;
        Shape clip = g.getClip();
        g.clipRect(0, 0, mapWidth, mapHeight);
        for (int i = 0; i < CLOUDS.length; i++) {
            int[] cloud = CLOUDS[i];
            int width = cloud[2];
            int height = cloud[3];
            int x = (int) ((cloud[0] + cloud[4] * seconds) % (mapWidth + width)) - width;
            shadows[i].draw(g, x, cloud[1], width, height, layer -> layer.drawImage(blob, 0, 0, width, height, null));
        }
        g.setClip(clip);
    }
}
