/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Loads the level map, wave schedule and sprites before opening the game.
 */
package towerdefense;

import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbLaunch;
import towerdefense.core.GameConfig;
import towerdefense.core.SpawnGroup;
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
            ClimbLaunch options = new ClimbLaunch(args);
            Long climbSeed = options.seed().isPresent() ? options.seed().getAsLong() : null;
            File root = options.positional().isEmpty() ? null : new File(options.positional().getFirst());
            File level = new File(root, GameConfig.LEVEL_FILE);
            GameMap map = MapLoader.load(level);
            MapLoader.loadPaintings(new File(root, GameConfig.BACKGROUND_DIR), level, map);
            Sprite.loadAll(new File(root, GameConfig.SPRITE_DIR));
            List<SpawnGroup> groups = WaveLoader.load(new File(root, GameConfig.WAVE_FILE));
            MusicPlayer music = new MusicPlayer(new File(root, GameConfig.MUSIC_DIR));
            SwingUtilities.invokeLater(() -> new GameFrame(map, groups, root, music, climbSeed).start());
        } catch (IOException | ConfigFormatException | IllegalArgumentException e) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Level loading error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
        }
    }
}
