/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns the game window and starts and joins its simulation thread.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.audio.MusicPlayer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.map.GameMap;
import towerdefense.rogue.Choice;
import towerdefense.rogue.RunState;

/** Hosts the map panel and coordinates shutdown with the game thread. */
public final class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final MusicPlayer music;
    private final GameMap map;
    private final List<SpawnGroup> groups;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private JPanel current;
    private SidePanel side;
    private GameLoop loop;
    private Thread gameThread;

    /** Creates the packed game window on the event dispatch thread. */
    public GameFrame(GameMap map, List<SpawnGroup> groups, List<String> mapNames, MusicPlayer music) {
        super("Tower Defense");
        this.map = map;
        this.groups = groups;
        this.music = music;
        content.add(new TitlePanel(this::play,
                () -> new ClimbController(this, map, mapNames).showDoors()), "title");
        content.registerKeyboardAction(event -> toggleMusic(), KeyStroke.getKeyStroke("B"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setContentPane(content);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            /** Stops the game before closing its window. */
            @Override
            public void windowClosing(WindowEvent event) {
                closeGame();
            }
        });
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** Opens the title screen and starts the background music. */
    public void start() {
        cards.show(content, "title");
        setVisible(true);
        music.play(GameConfig.BATTLE_TRACK);
    }

    private void play() {
        showBattle(new World(map, groups), null, null);
    }

    void showClimbBattle(World world, RunState run, Consumer<Boolean> ended) {
        showBattle(world, run, ended);
    }

    private void showBattle(World world, RunState run, Consumer<Boolean> ended) {
        clearCurrent();
        GamePanel panel;
        synchronized (world) {
            world.enableAutoStart();
            side = new SidePanel(world, music, run);
            panel = new GamePanel(world, side, run != null);
            loop = new GameLoop(world, panel::repaint);
            side.connectControls(panel, loop, ended);
        }
        JPanel game = new JPanel(new BorderLayout());
        game.add(panel, BorderLayout.CENTER);
        game.add(side, BorderLayout.EAST);
        showCard(game, "game");
        panel.requestFocusInWindow();
        gameThread = new Thread(loop, "Game Loop");
        gameThread.start();
    }

    void showChoice(String header, List<? extends Choice> choices, RunState run, IntConsumer choose) {
        clearCurrent();
        showCard(new ChoicePanel(header, choices, run, choose), "choice");
    }

    void showResult(RunState run) {
        clearCurrent();
        showCard(new RunResultPanel(run, this::showTitle), "result");
    }

    void showTitle() {
        clearCurrent();
        cards.show(content, "title");
    }

    private void showCard(JPanel card, String name) {
        current = card;
        content.add(card, name);
        cards.show(content, name);
        content.revalidate();
        content.repaint();
    }

    private void toggleMusic() {
        if (side == null) {
            music.setMuted(!music.isMuted());
        } else {
            side.toggleMusic();
        }
    }

    private void clearCurrent() {
        if (gameThread != null) {
            loop.stop();
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while closing the battle.", e);
            }
            gameThread = null;
            loop = null;
            side = null;
        }
        if (current != null) {
            content.remove(current);
            current = null;
        }
    }

    private void closeGame() {
        clearCurrent();
        music.close();
        dispose();
        System.exit(0);
    }
}
