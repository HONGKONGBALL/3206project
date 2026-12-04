/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises climb restart controls.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.RunStage;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;

import static java.awt.event.KeyEvent.VK_ESCAPE;
import static java.awt.event.KeyEvent.VK_R;

/** Headless restart checks driven from the Swing event thread. */
final class RestartChecks {
    private RestartChecks() { }

    /** Exercises climb battle and result controls. */
    static void run() throws Exception {
        MusicPlayer music = new MusicPlayer(new File(GameConfig.MUSIC_DIR));
        music.setMuted(true);
        climb(music);
        music.close();
    }

    private static void click(GamePanel map, Rectangle box) {
        int x = (int) box.getCenterX(), y = (int) box.getCenterY();
        map.dispatchEvent(new MouseEvent(map, MouseEvent.MOUSE_PRESSED, 0, 0,
                x, y, x, y, 1, false, MouseEvent.BUTTON1));
    }

    private static void climb(MusicPlayer music) throws Exception {
        GameContent game = new GameContent(new File("."), music, 37L, false);
        JourneyInputs.shortcut(game.screen(), "C");
        JourneyInputs.shortcut(game.screen(), "2");
        ClimbRun original = game.currentRun();
        JourneyInputs.shortcut(game.screen(), "1");
        BorderLayout layout = (BorderLayout) game.screen().getLayout();
        GamePanel map = (GamePanel) layout.getLayoutComponent(BorderLayout.CENTER);
        World world = original.getWorld();
        game.stepBattle();
        world.getPlayer().loseLives(1);
        assert world.getPlayer().getLives() == original.getDifficulty().getLives() - 1;
        map.setSize(map.getPreferredSize());
        ClimbUiChecks.press(map, VK_R, VK_R);
        assert world.getState() == GameState.BUILD && game.currentRun() == original;
        ClimbUiChecks.press(map, KeyEvent.VK_SPACE);
        game.stepBattle();
        ClimbUiChecks.press(map, VK_R);
        assert world.getState() == GameState.WAVE && game.currentRun() == original;
        ClimbUiChecks.press(map, VK_ESCAPE);
        game.stepBattle();
        ClimbUiChecks.press(map, VK_R);
        // Beside the centred Resume plaque, where a Restart button once sat, a click only inspects the tile.
        Rectangle resume = PauseMenu.RESUME.bounds(map);
        Rectangle restart = new Rectangle(resume.x + resume.width + GameConfig.TILE_SIZE, resume.y,
                resume.width / 2, resume.height);
        Point tile = GamePanel.tileAt(new Point((int) restart.getCenterX(), (int) restart.getCenterY()));
        assert !tile.equals(map.cursorTile());
        click(map, restart);
        assert map.cursorTile().equals(tile);
        assert world.getState() == GameState.PAUSED && game.currentRun() == original;
        assert original.getStage() == RunStage.BATTLE && world.getPlayer().getLives() == original.getDifficulty().getLives() - 1;
        click(map, PauseMenu.RESUME.bounds(map));
        game.stepBattle();
        assert world.getState() == GameState.WAVE;
        game.close();

        for (boolean win : List.of(true, false)) {
            try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of())) {
                World floor = ui.world();
                if (!win) floor.getPlayer().loseLives(floor.getPlayer().getLives());
                GameState result = win ? GameState.VICTORY : GameState.GAME_OVER;
                while (floor.getState() == GameState.BUILD || floor.getState() == GameState.WAVE) {
                    if (floor.getState() == GameState.BUILD) floor.startNextWave();
                    floor.update(GameConfig.STEP);
                    if (!floor.getEnemies().isEmpty()) floor.damageEnemy(floor.getEnemies().get(0), Integer.MAX_VALUE);
                }
                assert floor.getState() == result;
                ui.keys(VK_R);
                assert floor.getState() == result;
            }
        }
    }
}
