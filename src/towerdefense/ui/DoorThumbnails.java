/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Renders small door previews from each battlefield's terrain and paintings.
 */
package towerdefense.ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

final class DoorThumbnails {
    private static final double PREVIEW_SCALE = 0.5;
    private final File root;
    private final Map<String, BufferedImage> previews = new HashMap<>();

    DoorThumbnails(File root) { this.root = root; }

    BufferedImage get(String name) throws IOException, ConfigFormatException {
        BufferedImage image = previews.get(name);
        if (image != null) return image;
        String stem = name.toLowerCase(Locale.ROOT).replace(' ', '_');
        File level = new File(root, "data/maps/climb/" + stem + ".txt");
        GameMap map = MapLoader.loadClimb(level);
        MapLoader.loadPaintings(new File(root, "assets/backgrounds"), level, map);
        int width = (int) (GameConfig.MAP_COLS * GameConfig.TILE_SIZE * PREVIEW_SCALE);
        int height = (int) (GameConfig.MAP_ROWS * GameConfig.TILE_SIZE * PREVIEW_SCALE);
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.scale(PREVIEW_SCALE * map.scale(), PREVIEW_SCALE * map.scale());
        map.render(g);
        map.renderForeground(g);
        g.dispose();
        previews.put(name, image);
        return image;
    }
}
