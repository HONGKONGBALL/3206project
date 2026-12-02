/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Owns the game window and starts and joins its simulation thread.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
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

    /** Creates the packed game window on the event dispatch thread. */
    public GameFrame(World world, MusicPlayer music) {
        super("Tower Defense");
        this.music = music;
        SidePanel sidePanel = new SidePanel(world, music);
        GamePanel panel = new GamePanel(world, sidePanel);
        loop = new GameLoop(world, panel::repaint);
        sidePanel.connectControls(panel, loop);
        gameThread = new Thread(loop, "Game Loop");
        add(panel, BorderLayout.CENTER);
        add(sidePanel, BorderLayout.EAST);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            /** Gives the map keyboard focus when the window opens. */
            @Override
            public void windowOpened(WindowEvent event) {
                panel.requestFocusInWindow();
            }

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

    /** Opens the window and starts the simulation thread once. */
    public void start() {
        setVisible(true);
        music.play(GameConfig.BATTLE_TRACK);
        gameThread.start();
    }

    private void closeGame() {
        loop.stop();
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        music.close();
        dispose();
        System.exit(0);
    }
}
