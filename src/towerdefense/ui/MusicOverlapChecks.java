/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks desktop playback through climb battle transitions.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.List;
import javax.swing.SwingUtilities;
import towerdefense.audio.RecordingMusic;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Drives Swing on the EDT and simulation steps on the calling thread. */
final class MusicOverlapChecks {
    private final RecordingMusic audio = new RecordingMusic();
    private GameContent game;

    /** Exercises terminal battle events and their queued Swing callbacks. */
    static void run() throws Exception {
        MusicOverlapChecks checks = new MusicOverlapChecks();
        checks.climb(false);
        checks.climb(true);
    }

    private void climb(boolean summit) throws Exception {
        String level = summit ? "spire_gate" : "twin_passes";
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/" + level + ".txt"));
        SpawnGroup enemy = new SpawnGroup(1, summit ? Form.SPIRE_WARDEN : Form.GOBLIN, 1, 1, 0, summit ? 10 : 5, false);
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT, 37, summit ? 10 : 5, map, List.of(enemy), List.of());
        World world = run.getWorld();
        String cue = summit ? "boss" : "frostpass";
        SwingUtilities.invokeAndWait(() -> {
            game = new GameContent(new File("."), audio.player(), 37L, false);
            game.showTitle();
            audio.expect("battle");
            JourneyInputs.shortcut(game.screen(), "C");
            audio.expect("camp");
            ClimbController controller = new ClimbController(game, new File("."), run);
            game.showClimbBattle(world, run, won -> controller.showStage());
            audio.expect(cue);
            mapPanel().handleKey(KeyEvent.VK_ESCAPE);
            JourneyInputs.shortcut(game, "B");
            audio.expect(cue);
        });
        game.stepBattle();
        SwingUtilities.invokeAndWait(() -> {
            assert world.getState() == GameState.PAUSED;
            audio.expect();
            JourneyInputs.shortcut(game, "B");
            audio.expect();
            mapPanel().handleKey(KeyEvent.VK_ESCAPE);
        });
        game.stepBattle();
        SwingUtilities.invokeAndWait(() -> {
            audio.expect(cue);
            mapPanel().startWave();
        });
        game.stepBattle();
        if (summit) world.damageEnemy(world.getEnemies().getFirst(), Integer.MAX_VALUE);
        else world.getPlayer().loseLives(world.getPlayer().getLives());
        game.stepBattle();
        SwingUtilities.invokeAndWait(() -> {
            assert run.isVictory() == summit && game.screen() instanceof RunResultPanel;
            audio.expect("camp");
            JourneyInputs.shortcut(game, "B");
            audio.expect();
            game.showTitle();
            assert game.screen() instanceof TitlePanel;
            audio.expect();
            JourneyInputs.shortcut(game, "B");
            audio.expect("battle");
            game.close();
            audio.expect();
        });
    }

    private GamePanel mapPanel() {
        BorderLayout layout = (BorderLayout) game.screen().getLayout();
        return (GamePanel) layout.getLayoutComponent(BorderLayout.CENTER);
    }

}
