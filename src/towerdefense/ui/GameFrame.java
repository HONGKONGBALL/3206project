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
import javax.swing.JFrame;
import javax.swing.JPanel;
import towerdefense.audio.MusicPlayer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.World;

/** Hosts the map panel and coordinates shutdown with the game thread. */
public final class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final MusicPlayer music;
    private final GameLoop loop;
    private final Thread gameThread;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final GamePanel panel;

    /** Creates the packed game window on the event dispatch thread. */
    public GameFrame(World world, MusicPlayer music) {
        super("Tower Defense");
        this.music = music;
        SidePanel sidePanel = new SidePanel(world, music);
        panel = new GamePanel(world, sidePanel);
        loop = new GameLoop(world, panel::repaint);
        sidePanel.connectControls(panel, loop);
        gameThread = new Thread(loop, "Game Loop");
        JPanel game = new JPanel(new BorderLayout());
        game.add(panel, BorderLayout.CENTER);
        game.add(sidePanel, BorderLayout.EAST);
        content.add(new TitlePanel(this::play, sidePanel::toggleMusic), "title");
        content.add(game, "game");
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
        if (gameThread.getState() != Thread.State.NEW) {
            return;
        }
        cards.show(content, "game");
        panel.requestFocusInWindow();
        gameThread.start();
    }

    private void closeGame() {
        if (gameThread.isAlive()) {
            loop.stop();
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        music.close();
        dispose();
        System.exit(0);
    }
}
