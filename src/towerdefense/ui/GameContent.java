/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Hosts the title, climb decisions, battles and results in a shared Swing card deck.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.List;
import java.util.function.Consumer;
import java.io.File;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import towerdefense.audio.MusicPlayer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.map.GameMap;
import towerdefense.climb.run.ClimbRun;

/** The game screens shared by the desktop window and the fixed-step journey driver. */
final class GameContent extends JPanel implements ClimbScreens {
    private static final long serialVersionUID = 1L;
    private final MusicPlayer music;
    private final GameMap map;
    private final List<SpawnGroup> groups;
    private final CardLayout cards = new CardLayout();
    private final TitlePanel title;
    private final ClimbController climb;
    private final boolean realtime;
    private JPanel current;
    private SidePanel side;
    private GameLoop loop;
    private Thread gameThread;

    GameContent(GameMap map, List<SpawnGroup> groups, File root, MusicPlayer music, Long seed, boolean realtime) {
        this.map = map;
        this.groups = groups;
        this.music = music;
        this.realtime = realtime;
        setLayout(cards);
        climb = new ClimbController(this, root, null, seed);
        title = new TitlePanel(this::play, climb::showDifficulty);
        add(title, "title");
        GameInput.disableMethods(this);
        registerKeyboardAction(event -> toggleMusic(), KeyStroke.getKeyStroke("B"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    JPanel screen() { return current == null ? title : current; }
    ClimbRun currentRun() { return climb.currentRun(); }

    void stepBattle() {
        if (realtime || loop == null) throw new IllegalStateException("Manual battle clock is unavailable.");
        loop.stepWorld();
    }

    private void play() {
        music.play(GameConfig.BATTLE_TRACK);
        showBattle(new World(map, groups), null, null);
    }

    /** Starts the simulation for the selected climb door. */
    @Override
    public void showClimbBattle(World world, ClimbRun run, Consumer<Boolean> ended) {
        showBattle(world, run, won -> {
            if (!realtime) {
                ended.accept(won);
                return;
            }
            Timer delay = new Timer(GameConfig.CLIMB_END_DELAY_MS, e -> {
                clearCurrent();
                ended.accept(won);
            });
            delay.setRepeats(false);
            delay.start();
        });
    }

    private void showBattle(World world, ClimbRun run, Consumer<Boolean> ended) {
        clearCurrent();
        GamePanel panel;
        synchronized (world) {
            world.enableAutoStart();
            side = new SidePanel(world, music, run);
            panel = new GamePanel(world, side, run);
            loop = run == null ? new GameLoop(world, panel::repaint) : new GameLoop(world, panel::repaint, run.getCommands());
            side.connectControls(panel, loop, ended);
        }
        JPanel game = new JPanel(new BorderLayout());
        game.add(panel, BorderLayout.CENTER);
        game.add(side, BorderLayout.EAST);
        if (run != null) side.connectPreview(game);
        showCard(game, "game");
        if (panel.isShowing()) panel.requestFocusInWindow();
        if (realtime) {
            gameThread = new Thread(loop, "Game Loop");
            gameThread.start();
        }
    }

    /** Shows the current climb choices. */
    @Override
    public void showChoice(ChoicePanel panel) {
        music.play(ClimbMusic.camp());
        clearCurrent();
        showCard(panel, "choice");
    }

    /** Displays the settled run result. */
    @Override
    public void showResult(ClimbRun run) {
        music.play(ClimbMusic.camp());
        clearCurrent();
        RunResultPanel panel = new RunResultPanel(run, new File(GameConfig.CLIMB_SCORE_FILE), this::showTitle);
        showCard(panel, "result");
        panel.focusName();
    }

    /** Reports a map-loading failure to the player. */
    @Override
    public void showMapError(String message) {
        if (java.awt.GraphicsEnvironment.isHeadless()) throw new IllegalStateException(message);
        GameInput.showError(isShowing() ? this : null, message, "Map loading error");
    }

    void showTitle() {
        music.play(GameConfig.BATTLE_TRACK);
        clearCurrent();
        selectCard(title, "title");
    }

    private void showCard(JPanel card, String name) {
        current = card;
        GameInput.disableMethods(card);
        add(card, name);
        selectCard(card, name);
    }

    private void selectCard(JPanel card, String name) {
        cards.show(this, name);
        revalidate();
        repaint();
        ScreenRefresh.refresh(card);
    }

    private void toggleMusic() {
        if (java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()
                instanceof javax.swing.text.JTextComponent) return;
        if (side == null) {
            music.setMuted(!music.isMuted());
        } else {
            side.toggleMusic();
        }
    }

    void clearCurrent() {
        if (gameThread != null) {
            loop.stop();
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while closing the battle.", e);
            }
            gameThread = null;
        }
        loop = null;
        side = null;
        if (current != null) {
            remove(current);
            current = null;
        }
    }

    void close() {
        clearCurrent();
        music.close();
    }
}
