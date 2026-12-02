/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Mounts a climb battle at the shipping resolution for input checks.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Relic;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;

/** EDT-owned battle assembled from the same controls and command queue as the game window. */
final class BattleUiFixture implements AutoCloseable {
    private final ClimbRun run;
    private final World world;
    private final SidePanel side;
    private final GamePanel map;
    private final JPanel battle = new JPanel(new BorderLayout());
    private final MusicPlayer music = new MusicPlayer(new File("assets/music"));

    BattleUiFixture(String level, List<Relic> relics) throws Exception {
        this(ClimbRun.standalone(Difficulty.KNIGHT, 0, 1,
                MapLoader.loadClimb(new File("data/maps/climb/" + level + ".txt")),
                List.of(new SpawnGroup(2, Form.GOBLIN, 1, 1, 20, 1, false)),
                List.of(TowerType.WAR_BANNER), relics));
    }

    BattleUiFixture(ClimbRun run) {
        this.run = run;
        world = run.getWorld();
        music.setMuted(true);
        side = new SidePanel(world, music, run);
        map = new GamePanel(world, side, run);
        battle.add(map, BorderLayout.CENTER);
        battle.add(side, BorderLayout.EAST);
        side.connectControls(map, new GameLoop(world, map::repaint, run.getCommands()), won -> { });
        side.connectPreview(battle);
        ClimbUiChecks.paint(battle, 1000, 480);
    }

    World world() { return world; }
    ClimbRun run() { return run; }
    SidePanel side() { return side; }
    GamePanel map() { return map; }
    JPanel battle() { return battle; }
    String message() { return ((JTextArea) child(c -> c instanceof JTextArea)).getText(); }
    TowerCard towerCard() { return (TowerCard) child(c -> c instanceof TowerCard); }
    RunInventoryCard inventory() { return (RunInventoryCard) child(c -> c instanceof RunInventoryCard); }
    WavePreview preview() { return (WavePreview) child(c -> c instanceof WavePreview); }

    void keys(int... keys) { ClimbUiChecks.press(map, keys); }

    void tile(int col, int row) {
        int tile = GameConfig.TILE_SIZE;
        mouse(map, MouseEvent.MOUSE_PRESSED, col * tile + tile / 2, row * tile + tile / 2);
    }

    void click(JButton button) {
        int x = button.getWidth() / 2, y = button.getHeight() / 2;
        mouse(button, MouseEvent.MOUSE_PRESSED, x, y);
        mouse(button, MouseEvent.MOUSE_RELEASED, x, y);
    }

    void mouse(Component target, int event, int x, int y) {
        int button = event == MouseEvent.MOUSE_MOVED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1;
        target.dispatchEvent(new MouseEvent(target, event, 0, 0, x, y, x, y, 1, false, button));
    }

    JButton musicButton() {
        return (JButton) child(c -> c instanceof JButton && "Music".equals(c.getAccessibleContext().getAccessibleName()));
    }

    JButton button(String prefix) {
        return (JButton) child(c -> c instanceof JButton && ((JButton) c).getText().startsWith(prefix));
    }

    private Component child(Predicate<Component> matches) {
        for (Component item : side.getComponents()) if (matches.test(item)) return item;
        throw new AssertionError("Missing battle control");
    }

    void drain() { synchronized (world) { run.getCommands().drain(); } }

    /** Releases the battle controls and audio device used by this fixture. */
    @Override
    public void close() { side.removeNotify(); music.close(); }
}
