/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Paints the game's Swing panels on the event thread at a fixed scale.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Produces full-viewport images using the same panels as the game window. */
public final class ClimbShotGallery {
    private final File output;
    private int count;

    private ClimbShotGallery(File output) { this.output = output; }

    /** Loads game art and renders the fixed gallery on Swing's event dispatch thread. */
    public static void write(File output) throws Exception {
        Path target = output.getCanonicalFile().toPath();
        for (String gameDirectory : new String[]{"assets", "data"}) {
            if (target.startsWith(new File(gameDirectory).getCanonicalFile().toPath())) {
                throw new IOException("Choose a gallery directory outside the game's resources.");
            }
        }
        Files.createDirectories(target);
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        ClimbShotGallery gallery = new ClimbShotGallery(target.toFile());
        SwingUtilities.invokeAndWait(() -> {
            try {
                new ClimbShotStages(gallery).capture();
            } catch (Exception e) {
                throw new IllegalStateException("Could not finish the climb gallery", e);
            }
        });
        System.out.println("Rendered " + gallery.count + " PNGs at 2000 × 960 to " + target);
    }

    void save(String name, JPanel panel) throws IOException {
        int height = GameConfig.MAP_ROWS * GameConfig.TILE_SIZE;
        int width = GameConfig.MAP_COLS * GameConfig.TILE_SIZE + GameConfig.SIDE_PANEL_WIDTH;
        panel.setSize(width, height);
        layout(panel);
        BufferedImage image = new BufferedImage(width * 2, height * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.scale(2, 2);
            panel.printAll(g);
        } finally {
            g.dispose();
        }
        if (!ImageIO.write(image, "png", new File(output, name + ".png"))) {
            throw new IOException("PNG writer unavailable.");
        }
        count++;
        System.out.println(new File(output, name + ".png"));
    }

    private void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) layout((Container) child);
        }
    }
}
