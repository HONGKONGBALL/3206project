/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns the game window and starts and joins its simulation thread.
 */
package towerdefense.ui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JFrame;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.map.GameMap;

/** Hosts the shipping game screens in a desktop window. */
public final class GameFrame extends JFrame implements ClimbScreens {
    private static final long serialVersionUID = 1L;
    private final GameContent content;

    /** Creates a game window that generates a fresh seed for each climb. */
    public GameFrame(GameMap map, List<SpawnGroup> groups, File root, MusicPlayer music) {
        this(map, groups, root, music, null);
    }

    /** Creates a game window, optionally fixing its interactive climb seed. */
    public GameFrame(GameMap map, List<SpawnGroup> groups, File root, MusicPlayer music, Long climbSeed) {
        super("Tower Defense");
        content = new GameContent(map, groups, root, music, climbSeed, true);
        setContentPane(content);
        GameInput.disableMethods(this);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            /** Stops the game before closing its window. */
            @Override
            public void windowClosing(WindowEvent event) {
                content.close();
                dispose();
                System.exit(0);
            }
        });
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** Opens the battle screen for the selected door. */
    @Override
    public void showClimbBattle(World world, ClimbRun run, Consumer<Boolean> ended) {
        content.showClimbBattle(world, run, ended);
    }

    /** Displays the current climb decision in the window. */
    @Override
    public void showChoice(ChoicePanel panel) { content.showChoice(panel); }

    /** Displays the result and its qualifying score editor. */
    @Override
    public void showResult(ClimbRun run) { content.showResult(run); }

    /** Presents a map loading error to the player. */
    @Override
    public void showMapError(String message) { content.showMapError(message); }

    /** Opens the title screen and starts its music. */
    public void start() {
        content.showTitle();
        setVisible(true);
    }
}
