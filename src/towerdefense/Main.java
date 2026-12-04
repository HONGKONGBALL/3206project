/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Loads the sprites before opening the game.
 */
package towerdefense;

import java.io.File;
import java.io.IOException;
import towerdefense.ui.GameInput;
import javax.swing.SwingUtilities;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbLaunch;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.io.GameFiles;
import towerdefense.ui.GameFrame;

/** Entry point for the Swing game. */
public final class Main {
    private Main() {
    }

    /** Loads the artwork and schedules the window or a startup error on the EDT. */
    public static void main(String[] args) {
        try {
            ClimbLaunch options = new ClimbLaunch(args);
            Long climbSeed = options.seed().isPresent() ? options.seed().getAsLong() : null;
            File root = GameFiles.mount(options.positional().isEmpty() ? null : new File(options.positional().getFirst()));
            MusicPlayer music = MusicPlayer.forLaunch(root);
            Sprite.loadAll(new File(root, GameConfig.SPRITE_DIR));
            SwingUtilities.invokeLater(() -> new GameFrame(root, music, climbSeed).start());
        } catch (IOException | IllegalArgumentException e) {
            SwingUtilities.invokeLater(() -> {
                GameInput.showError(null, e.getMessage(), "Startup error");
                System.exit(1);
            });
        }
    }
}
