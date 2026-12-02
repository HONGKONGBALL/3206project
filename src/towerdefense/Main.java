/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Loads the level map, wave schedule and sprites before opening the game.
 */
package towerdefense;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.MapLoader;
import towerdefense.io.WaveLoader;
import towerdefense.map.GameMap;
import towerdefense.ui.GameFrame;

/** Entry point for the Swing game. */
public final class Main {
    private Main() {
    }

    /** Loads the level and schedules the window or a startup error on the EDT. */
    public static void main(String[] args) {
        try {
            File root = args.length == 0 ? null : new File(args[0]);
            File level = new File(root, GameConfig.LEVEL_FILE);
            GameMap map = MapLoader.load(level);
            loadBackground(new File(root, GameConfig.BACKGROUND_DIR), level, map);
            Sprite.loadAll(new File(root, GameConfig.SPRITE_DIR));
            World world = new World(map, WaveLoader.load(new File(root, GameConfig.WAVE_FILE)));
            world.enableAutoStart();
            SwingUtilities.invokeLater(() -> new GameFrame(world).start());
        } catch (IOException | ConfigFormatException e) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Level loading error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
        }
    }

    private static void loadBackground(File directory, File level, GameMap map) throws IOException {
        String name = level.getName();
        File file = new File(directory, name.substring(0, name.lastIndexOf('.')) + ".png");
        if (file.exists()) {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                throw new IOException("Cannot decode background " + file);
            }
            map.setBackground(image);
        }
    }
}
