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
import towerdefense.core.GameLoop;
import towerdefense.core.GameListener;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;

/** The game HUD and its mouse controls. */
public final class SidePanel extends JPanel implements GameListener {
    private static final long serialVersionUID = 1L;
    private final World world;
    private final JLabel gold = new JLabel();
    private final JLabel lives = new JLabel();
    private final JLabel wave = new JLabel();
    private final JLabel score = new JLabel();
    private final JLabel state = new JLabel();
    private final JLabel countdown = new JLabel();
    private final JLabel selected = new JLabel();
    private final JButton start = new JButton("Start now (Space)");
    private final JButton speed = new JButton();
    private final JButton save = new JButton("Save (K)");
    private final JButton load = new JButton("Load (L)");
    private GamePanel mapPanel;
    private GameLoop loop;
    private final JButton pause = new JButton();
    private static final String BUILD_HINT = "Click a grass tile to build. Space starts the wave.";
    private final JTextArea message = new JTextArea(BUILD_HINT);

    /** Creates the status labels, tower details and controls. */
    public SidePanel(World world) {
        this.world = world;
        setLayout(new BorderLayout(0, 7));
        setBackground(new Color(38, 48, 43));
        setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        setPreferredSize(new Dimension(GameConfig.SIDE_PANEL_WIDTH, GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 2));
        rows.setOpaque(false);
        for (JLabel label : new JLabel[] {gold, lives, wave, score, state}) {
            label.setForeground(Color.WHITE);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
            rows.add(label);
        }
        countdown.setForeground(Color.WHITE);
        rows.add(countdown);
        for (JButton button : new JButton[] {start, pause, speed}) {
            button.setFocusable(false);
            rows.add(button);
        }
        JPanel files = new JPanel(new GridLayout(1, 2));
        save.setFocusable(false);
        load.setFocusable(false);
        files.add(save);
        files.add(load);
        rows.add(files);
        add(rows, BorderLayout.NORTH);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setForeground(Color.WHITE);
        JPanel details = new JPanel(new BorderLayout(0, 7));
        details.setOpaque(false);
        selected.setForeground(Color.WHITE);
        details.add(selected, BorderLayout.NORTH);
        details.add(message, BorderLayout.CENTER);
        add(details, BorderLayout.CENTER);
        world.addListener(this);
    }

    void connectControls(GamePanel panel, GameLoop gameLoop) {
        mapPanel = panel;
        loop = gameLoop;
        save.addActionListener(event -> panel.saveGame());
        load.addActionListener(event -> panel.loadGame());
        start.addActionListener(event -> panel.startWave());
        pause.addActionListener(event -> panel.togglePause());
        speed.addActionListener(event -> toggleSpeed());
        refresh(panel);
        new Timer(GameConfig.HUD_REFRESH_MS, event -> refresh(panel)).start();
    }

    void toggleSpeed() {
        loop.setSpeedMultiplier(loop.getSpeedMultiplier() == 1 ? 2 : 1);
    }

    void showMessage(String text) {
        message.setText(text);
    }

    void showBuildHint() {
        showMessage(BUILD_HINT);
    }

    private void refresh(GamePanel panel) {
        synchronized (world) {
            GameState phase = world.getState();
            gold.setText("Gold: " + world.getPlayer().getGold());
            lives.setText("Lives: " + world.getPlayer().getLives());
            wave.setText("Wave " + world.getCurrentWave() + " / " + world.getTotalWaves());
            score.setText("Score: " + world.getPlayer().getScore());
            state.setText(phase.getDisplayLabel());
            double remaining = world.getSecondsToNextWave();
            countdown.setText(phase == GameState.BUILD && remaining > 0
                    ? "Next wave in " + (int) Math.ceil(remaining - GameConfig.TIME_EPSILON) + " s" : "");
            speed.setText("Speed: " + loop.getSpeedMultiplier() + "x (F)");
            showTower(phase == GameState.BUILD || phase == GameState.WAVE ? panel.getSelectedTower() : null);
            save.setEnabled(phase == GameState.BUILD);
            load.setEnabled(phase == GameState.BUILD);
            start.setEnabled(phase == GameState.BUILD);
            pause.setEnabled(phase != GameState.VICTORY && phase != GameState.GAME_OVER);
            pause.setText(phase == GameState.PAUSED ? "Resume (Esc)" : "Pause (Esc)");
        }
    }

    private void showTower(Tower tower) {
        if (tower == null) {
            selected.setText("No tower selected");
            return;
        }
        String mode = tower.aimsAtTargets() ? tower.getTargeting().getDisplayLabel() : "All in range";
        selected.setText("<html><b>Selected tower</b><br>" + tower.getType().getDisplayName()
                + " · " + (tower.isElite() ? "Elite" : "Level " + tower.getLevel()) + "<br>" + tower.getStatsLine()
                + "<br>Range: " + tower.getRange() + " tiles<br>Interval: " + tower.getInterval()
                + " s<br>Targeting: " + mode + "<br>Sell: " + tower.getSellValue() + " gold</html>");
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
        SwingUtilities.invokeLater(() -> {
            showMessage(victory ? "All waves cleared." : "The base has fallen.");
            mapPanel.recordScore();
        });
    }

    /** Receives a shell impact at the given map position. */
    @Override
    public void onBlast(double x, double y) {
        // The map shows the shell impact.
    }
}
