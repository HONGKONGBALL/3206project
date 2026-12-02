/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays game resources, controls and messages beside the map.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.TowerType;

/** The game HUD and its mouse controls. */
public final class SidePanel extends JPanel implements GameListener {
    private static final long serialVersionUID = 1L;
    private final World world;
    private final JLabel gold = new JLabel();
    private final JLabel lives = new JLabel();
    private final JLabel wave = new JLabel();
    private final JLabel score = new JLabel();
    private final JLabel state = new JLabel();
    private final JButton build = new JButton("Build Arrow (" + TowerType.ARROW.getCost() + "g) [1]");
    private final JButton start = new JButton("Start Wave (Space)");
    private final JButton pause = new JButton();
    private final JTextArea message = new JTextArea("Build on grass, then start the wave.");

    /** Creates the controls and starts the periodic HUD refresh on the EDT. */
    public SidePanel(World world) {
        this.world = world;
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(38, 48, 43));
        setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        setPreferredSize(new Dimension(GameConfig.SIDE_PANEL_WIDTH, GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 6));
        rows.setOpaque(false);
        for (JLabel label : new JLabel[] {gold, lives, wave, score, state}) {
            label.setForeground(Color.WHITE);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
            rows.add(label);
        }
        for (JButton button : new JButton[] {build, start, pause}) {
            button.setFocusable(false);
            rows.add(button);
        }
        add(rows, BorderLayout.NORTH);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setForeground(Color.WHITE);
        add(message, BorderLayout.CENTER);
        world.addListener(this);
        refresh();
        new Timer(GameConfig.HUD_REFRESH_MS, event -> refresh()).start();
    }

    void connectControls(GamePanel panel) {
        build.addActionListener(event -> panel.beginBuild());
        start.addActionListener(event -> panel.startWave());
        pause.addActionListener(event -> panel.togglePause());
    }

    void showMessage(String text) {
        message.setText(text);
    }

    private void refresh() {
        synchronized (world) {
            GameState phase = world.getState();
            gold.setText("Gold: " + world.getPlayer().getGold());
            lives.setText("Lives: " + world.getPlayer().getLives());
            wave.setText("Wave " + world.getCurrentWave() + " / " + world.getTotalWaves());
            score.setText("Score: " + world.getPlayer().getScore());
            state.setText(phase.getDisplayLabel());
            build.setEnabled(phase == GameState.BUILD || phase == GameState.WAVE);
            start.setEnabled(phase == GameState.BUILD);
            pause.setEnabled(phase != GameState.VICTORY && phase != GameState.GAME_OVER);
            pause.setText(phase == GameState.PAUSED ? "Resume (P)" : "Pause (P)");
        }
    }

    private void postMessage(String text) {
        SwingUtilities.invokeLater(() -> showMessage(text));
    }

    /** Receives the kill notification. */
    @Override
    public void onEnemyKilled(Enemy enemy) {
        // Kills are already visible in the gold counter.
    }

    /** Posts an escape message. */
    @Override
    public void onEnemyEscaped(Enemy enemy) {
        int cost = enemy.getLivesCost();
        postMessage("An enemy reached the base: -" + cost + (cost == 1 ? " life." : " lives."));
    }

    /** Posts the completed wave number and its gold bonus. */
    @Override
    public void onWaveCleared(int wave) {
        int bonus = GameConfig.WAVE_GOLD_BASE + GameConfig.WAVE_GOLD_PER_WAVE * wave;
        postMessage("Wave " + wave + " cleared: +" + bonus + " gold.");
    }

    /** Posts the outcome of the game. */
    @Override
    public void onGameEnded(boolean victory) {
        postMessage(victory ? "All waves cleared." : "The base has fallen.");
    }
}
