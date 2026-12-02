/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays game resources, controls and messages beside the map.
 */
package towerdefense.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import towerdefense.audio.MusicPlayer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.GameListener;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.rogue.Relic;
import towerdefense.rogue.RunState;

/** The game HUD and its mouse controls. */
public final class SidePanel extends JPanel implements GameListener {
    private static final long serialVersionUID = 1L;
    private static final int LEFT = 8;
    private static final int HALF = 90;
    private static final int GAP = 4;
    private static final int RIGHT = LEFT + HALF + GAP;
    private static final int WIDTH = HALF * 2 + GAP;
    private static final int ROW_HEIGHT = 26;
    private static final int FIRST_STATS_Y = 8;
    private static final int SECOND_STATS_Y = 38;
    private static final int STATE_Y = 70;
    private static final int STATE_HEIGHT = 34;
    private static final int PREVIEW_Y = 108;
    private static final int PREVIEW_HEIGHT = 52;
    private static final int START_Y = 166;
    private static final int PLAY_Y = 196;
    private static final int FILE_WIDTH = 75;
    private static final int LOAD_X = LEFT + FILE_WIDTH + GAP;
    private static final int MUSIC_X = LOAD_X + FILE_WIDTH + GAP;
    private static final int FILE_Y = 226;
    private static final int CARD_Y = 260;
    private static final int CARD_HEIGHT = 126;
    private static final int MESSAGE_Y = 392;
    private static final int MESSAGE_HEIGHT = 80;
    private static final int PADDING = 6;
    private final World world;
    private final MusicPlayer music;
    private final PixelButton musicButton = new PixelButton(Sprite.ICON_MUSIC);
    private final StatChip gold = new StatChip(Sprite.ICON_GOLD);
    private final StatChip lives = new StatChip(Sprite.ICON_LIVES);
    private final StatChip wave = new StatChip(Sprite.ICON_WAVE);
    private final StatChip score = new StatChip(Sprite.ICON_SCORE);
    private final StateBlock state;
    private final WavePreview preview;
    private final TowerCard selected = new TowerCard();
    private final PixelButton start = new PixelButton("Start now (Space)");
    private final PixelButton pause = new PixelButton("Pause (Esc)");
    private final PixelButton speed = new PixelButton("Speed: 1x (F)");
    private final PixelButton save = new PixelButton("Save (K)");
    private final PixelButton load = new PixelButton("Load (L)");
    private final RunState run;
    private final String floorLabel;
    private final Timer refreshTimer;
    private Consumer<Boolean> gameEnded;
    private GamePanel mapPanel;
    private GameLoop loop;
    private static final String BUILD_HINT = "Click a grass tile to build. Space starts the wave.";
    private final JTextArea message = new JTextArea(BUILD_HINT);

    /** Creates the status labels, tower details and controls. */
    public SidePanel(World world, MusicPlayer music) {
        this(world, music, null);
    }

    SidePanel(World world, MusicPlayer music, RunState run) {
        this.run = run;
        floorLabel = run == null ? "" : "Floor " + run.getFloor() + " / " + GameConfig.ROGUE_FLOORS;
        refreshTimer = new Timer(GameConfig.HUD_REFRESH_MS, event -> refresh());
        this.world = world;
        this.music = music;
        musicButton.setStruck(music.isMuted());
        setLayout(null);
        setPreferredSize(new Dimension(GameConfig.SIDE_PANEL_WIDTH, GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        state = new StateBlock(world);
        preview = new WavePreview(world);
        placeControls();
        synchronized (world) {
            world.addListener(this);
        }
    }

    private void placeControls() {
        place(gold, LEFT, FIRST_STATS_Y, HALF, ROW_HEIGHT);
        place(lives, RIGHT, FIRST_STATS_Y, HALF, ROW_HEIGHT);
        place(wave, LEFT, SECOND_STATS_Y, HALF, ROW_HEIGHT);
        place(score, RIGHT, SECOND_STATS_Y, HALF, ROW_HEIGHT);
        place(state, LEFT, STATE_Y, WIDTH, STATE_HEIGHT);
        place(preview, LEFT, PREVIEW_Y, WIDTH, PREVIEW_HEIGHT);
        place(start, LEFT, START_Y, WIDTH, ROW_HEIGHT);
        place(pause, LEFT, PLAY_Y, HALF, ROW_HEIGHT);
        place(speed, RIGHT, PLAY_Y, HALF, ROW_HEIGHT);
        place(save, LEFT, FILE_Y, FILE_WIDTH, ROW_HEIGHT);
        place(load, LOAD_X, FILE_Y, FILE_WIDTH, ROW_HEIGHT);
        place(musicButton, MUSIC_X, FILE_Y, ROW_HEIGHT, ROW_HEIGHT);
        place(selected, LEFT, CARD_Y, WIDTH, CARD_HEIGHT);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setFont(HudStyle.labelFont());
        message.setForeground(HudStyle.light());
        int messageHeight = run == null ? MESSAGE_HEIGHT - 2 * PADDING : progressTop() - MESSAGE_Y - PADDING;
        place(message, LEFT + PADDING, MESSAGE_Y + PADDING, WIDTH - 2 * PADDING, messageHeight);
    }

    private void place(JComponent component, int x, int y, int width, int height) {
        component.setBounds(x, y, width, height);
        add(component);
    }

    /** Paints the panel texture, divider and message box. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Sprite.PANEL.drawInto((Graphics2D) g, 0, 0, getWidth(), getHeight());
        g.setColor(HudStyle.outline());
        g.fillRect(0, 0, 2, getHeight());
        HudStyle.box(g, LEFT, MESSAGE_Y, WIDTH, MESSAGE_HEIGHT);
        if (run != null) {
            drawProgress((Graphics2D) g);
        }
    }

    private int progressTop() {
        int labelWidth = getFontMetrics(HudStyle.labelFont()).stringWidth(floorLabel);
        int iconSpace = WIDTH - 3 * PADDING - labelWidth;
        int stride = GameConfig.CLIMB_HUD_ICON + GameConfig.CLIMB_ICON_GAP;
        int firstRow = (iconSpace + GameConfig.CLIMB_ICON_GAP) / stride;
        int top = MESSAGE_Y + MESSAGE_HEIGHT - PADDING - GameConfig.CLIMB_HUD_ICON;
        return run.getRelics().size() > firstRow ? top - stride : top;
    }

    private void drawProgress(Graphics2D g) {
        int left = LEFT + PADDING;
        int y = progressTop();
        int size = GameConfig.CLIMB_HUD_ICON;
        g.setFont(HudStyle.labelFont());
        g.setColor(HudStyle.light());
        g.drawString(floorLabel, left, y + HudStyle.baseline(g, size));
        int x = left + g.getFontMetrics().stringWidth(floorLabel) + PADDING;
        for (Relic relic : run.getRelics()) {
            if (x + size > LEFT + WIDTH - PADDING) {
                x = left;
                y += size + GameConfig.CLIMB_ICON_GAP;
            }
            relic.getIcon().drawInto(g, x, y, size, size);
            x += size + GameConfig.CLIMB_ICON_GAP;
        }
    }

    void connectControls(GamePanel panel, GameLoop gameLoop, Consumer<Boolean> ended) {
        mapPanel = panel;
        gameEnded = run == null ? victory -> panel.recordScore() : ended;
        loop = gameLoop;
        save.addActionListener(event -> panel.saveGame());
        load.addActionListener(event -> panel.loadGame());
        start.addActionListener(event -> panel.startWave());
        pause.addActionListener(event -> panel.togglePause());
        musicButton.addActionListener(event -> toggleMusic());
        speed.addActionListener(event -> toggleSpeed());
        refresh();
        refreshTimer.start();
    }

    /** Stops the HUD clock when the frame removes this battle. */
    @Override
    public void removeNotify() {
        refreshTimer.stop();
        super.removeNotify();
    }

    void toggleMusic() {
        music.setMuted(!music.isMuted());
        musicButton.setStruck(music.isMuted());
        String problem = music.getProblem();
        showMessage(problem != null ? problem : (music.isMuted() ? "Music off." : "Music on."));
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

    private void refresh() {
        synchronized (world) {
            GameState phase = world.getState();
            gold.setValue(Integer.toString(world.getPlayer().getGold()));
            lives.setValue(Integer.toString(world.getPlayer().getLives()));
            wave.setValue(world.getCurrentWave() + " / " + world.getTotalWaves());
            score.setValue(Integer.toString(world.getPlayer().getScore()));
            state.repaint();
            preview.repaint();
            speed.setText("Speed: " + loop.getSpeedMultiplier() + "x (F)");
            selected.showTower(phase == GameState.BUILD || phase == GameState.WAVE ? mapPanel.getSelectedTower() : null);
            save.setEnabled(run == null && phase == GameState.BUILD);
            load.setEnabled(run == null && phase == GameState.BUILD);
            start.setEnabled(phase == GameState.BUILD);
            pause.setEnabled(phase != GameState.VICTORY && phase != GameState.GAME_OVER);
            pause.setText(phase == GameState.PAUSED ? "Resume (Esc)" : "Pause (Esc)");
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
        int bonus = world.getLastWaveBonus();
        postMessage("Wave " + wave + " cleared: +" + bonus + " gold.");
    }

    /** Posts the outcome of the game. */
    @Override
    public void onGameEnded(boolean victory) {
        SwingUtilities.invokeLater(() -> {
            showMessage(victory ? "All waves cleared." : "The base has fallen.");
            gameEnded.accept(victory);
        });
    }

    /** Receives a shell impact at the given map position. */
    @Override
    public void onBlast(double x, double y) {
        // The map shows the shell impact.
    }
}
