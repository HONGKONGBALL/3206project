/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises restart confirmation, campaign resets and fresh climb runs.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import javax.swing.JTextArea;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.RunStage;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.io.ScoreEntry;
import towerdefense.io.WaveLoader;

import static java.awt.event.KeyEvent.VK_ESCAPE;
import static java.awt.event.KeyEvent.VK_F;
import static java.awt.event.KeyEvent.VK_R;

/** Headless restart checks driven from the Swing event thread. */
final class RestartChecks {
    private RestartChecks() { }

    /** Exercises both battle modes and their result screens. */
    static void run() throws Exception {
        World world = new World(MapLoader.load(new File(GameConfig.LEVEL_FILE)),
                WaveLoader.load(new File(GameConfig.WAVE_FILE)));
        MusicPlayer music = new MusicPlayer(new File(GameConfig.MUSIC_DIR));
        music.setMuted(true);
        SidePanel side = new SidePanel(world, music);
        GamePanel map = new GamePanel(world, side);
        map.setSize(map.getPreferredSize());
        GameLoop loop = new GameLoop(world, map::repaint);
        side.connectControls(map, loop, null);
        world.enableAutoStart();
        world.placeTower(TowerType.ARROW, 0, 0);
        world.startNextWave();
        loop.stepWorld();
        world.damageEnemy(world.getEnemies().get(0), Integer.MAX_VALUE);
        for (int step = 0; step < 90; step++) loop.stepWorld();
        assert world.getState() == GameState.WAVE && !world.getEnemies().isEmpty() && world.getStats().getKills() > 0;
        assert !world.getTowers().isEmpty() && world.getPlayer().getGold() != GameConfig.STARTING_GOLD;
        world.getPlayer().loseLives(1);
        world.getPlayer().addScore(10);
        JTextArea message = (JTextArea) Arrays.stream(side.getComponents())
                .filter(JTextArea.class::isInstance).findFirst().orElseThrow();

        map.handleKey(VK_F);
        KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        KeyEvent press = new KeyEvent(map, KeyEvent.KEY_PRESSED, 0, 0, VK_R, 'r');
        keyboard.redispatchEvent(map, press);
        assert world.getCurrentWave() == 0 && world.getState() == GameState.BUILD;
        assert world.getPlayer().getGold() == GameConfig.STARTING_GOLD;
        assert world.getPlayer().getLives() == GameConfig.STARTING_LIVES && world.getPlayer().getScore() == 0;
        assert world.getEnemies().isEmpty() && world.getProjectiles().isEmpty() && world.getTowers().isEmpty();
        assert world.getSecondsToNextWave() == Double.POSITIVE_INFINITY;
        assert loop.getSpeedMultiplier() == 2 && music.isMuted() && message.getText().equals("Restarted from wave 1.");
        assert world.getStats().getKills() == 0;
        loop.stepWorld();
        assert world.getSecondsToNextWave() == Double.POSITIVE_INFINITY;
        world.getPlayer().earn(1);
        keyboard.redispatchEvent(map, new KeyEvent(map, KeyEvent.KEY_PRESSED, 0, 0, VK_R, 'r'));
        assert world.getPlayer().getGold() == GameConfig.STARTING_GOLD + 1;
        keyboard.redispatchEvent(map, new KeyEvent(map, KeyEvent.KEY_RELEASED, 0, 0, VK_R, 'r'));
        pauseMenu(world, map);
        campaignResult(world, map);
        climb(music);
        music.close();
    }

    private static void pauseMenu(World world, GamePanel map) {
        map.handleKey(VK_ESCAPE);
        assert world.getState() == GameState.PAUSED;
        click(map, PauseMenu.RESUME.bounds(map));
        assert world.getState() == GameState.BUILD;
        for (boolean mouse : List.of(true, false)) {
            world.startNextWave();
            map.handleKey(VK_ESCAPE);
            assert world.getState() == GameState.PAUSED;
            if (mouse) click(map, PauseMenu.RESTART.bounds(map));
            else map.handleKey(VK_R);
            assert world.getState() == GameState.BUILD && world.getCurrentWave() == 0;
        }
    }

    private static void click(GamePanel map, Rectangle box) {
        int x = (int) box.getCenterX(), y = (int) box.getCenterY();
        map.dispatchEvent(new MouseEvent(map, MouseEvent.MOUSE_PRESSED, 0, 0,
                x, y, x, y, 1, false, MouseEvent.BUTTON1));
    }

    private static void campaignResult(World world, GamePanel map) throws Exception {
        world.getPlayer().loseLives(GameConfig.STARTING_LIVES);
        world.update(GameConfig.STEP);
        map.handleKey(VK_R);
        assert world.getState() == GameState.GAME_OVER;
        // Supply the entry normally recorded by the desktop name dialog.
        Field scores = GamePanel.class.getDeclaredField("scores");
        scores.setAccessible(true);
        Field current = ScoreBoard.class.getDeclaredField("current");
        current.setAccessible(true);
        current.set(scores.get(map), new ScoreEntry("Player", 0, 0, "2026-12-03"));
        map.handleKey(VK_R);
        assert world.getState() == GameState.BUILD && world.getPlayer().getLives() == GameConfig.STARTING_LIVES;
    }

    private static void climb(MusicPlayer music) throws Exception {
        GameContent game = new GameContent(MapLoader.load(new File(GameConfig.LEVEL_FILE)),
                List.of(), new File("."), music, 37L, false);
        JourneyInputs.shortcut(game.screen(), "C");
        JourneyInputs.shortcut(game.screen(), "2");
        ClimbRun original = game.currentRun();
        JourneyInputs.shortcut(game.screen(), "1");
        BorderLayout layout = (BorderLayout) game.screen().getLayout();
        GamePanel map = (GamePanel) layout.getLayoutComponent(BorderLayout.CENTER);
        World world = original.getWorld();
        game.stepBattle();
        world.getPlayer().loseLives(1);
        world.restart();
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
        Rectangle restart = PauseMenu.RESTART.bounds(map);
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
