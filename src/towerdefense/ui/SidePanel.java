/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays game resources, controls and messages beside the map.
 */
package towerdefense.ui;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Relic;
import towerdefense.climb.run.RunConfig;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.core.GameLoop;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

/** The game HUD and its mouse controls. */
public final class SidePanel extends JPanel implements GameListener {
    private static final long serialVersionUID = 1L;
    private final World world;
    private final MusicPlayer music;
    private final PixelButton musicButton = new PixelButton(Sprite.ICON_MUSIC);
    private final StatChip gold = new StatChip(Sprite.ICON_GOLD);
    private final StatChip lives = new StatChip(Sprite.ICON_LIVES);
    private final StatChip wave = new StatChip(Sprite.ICON_WAVE);
    private final StatChip score = new StatChip(Sprite.ICON_SCORE);
    private final StateBlock state;
    private final WavePreview preview;
    private final TowerCard selected;
    private final PixelButton start = new PixelButton("Start now (Space)");
    private final PixelButton pause = new PixelButton("Pause (Esc)");
    private final PixelButton speed = new PixelButton("Speed: 1x (F)");
    private final PixelButton save = new PixelButton("Save (K)");
    private final PixelButton load = new PixelButton("Load (L)");
    private final ClimbRun run;
    private final BattleHudLayout layout;
    private final PixelButton inventoryButton = new PixelButton("Run inventory (I)");
    private final RunInventoryCard inventory = new RunInventoryCard(this::updateMessage);
    private String battleMessage;
    private String inspection;
    private GameState lastPhase;
    private final StatChip shards = new StatChip(Sprite.SHARD);
    private final javax.swing.JLabel progress = new javax.swing.JLabel();
    private final Timer refreshTimer;
    private Consumer<Boolean> gameEnded;
    private GamePanel mapPanel;
    private GameLoop loop;
    private PreviewFocus previewFocus;
    private final BattleOrders orders;
    private final String buildHint;
    private final JTextArea message = new JTextArea();

    /** Creates the status labels, tower details and controls. */
    public SidePanel(World world, MusicPlayer music) {
        this(world, music, null);
    }

    SidePanel(World world, MusicPlayer music, ClimbRun run) {
        message.enableInputMethods(false);
        this.run = run;
        selected = run == null ? new TowerCard() : new ClimbTowerCard();
        orders = run == null ? null : new BattleOrders(world, run, this::showMessage);
        refreshTimer = new Timer(GameConfig.HUD_REFRESH_MS, event -> refresh());
        this.world = world;
        this.music = music;
        musicButton.setStruck(music.isMuted());
        layout = new BattleHudLayout(this, run != null);
        buildHint = run == null ? "Click grass to build. Space calls a wave. R restarts."
                : "Click grass to build. Space calls a wave.";
        battleMessage = buildHint;
        message.setText(buildHint);
        setPreferredSize(new Dimension(GameConfig.SIDE_PANEL_WIDTH, GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        state = new StateBlock(world);
        preview = new WavePreview(world, run != null);
        placeControls();
        synchronized (world) { world.addListener(this); }
    }

    private void placeControls() {
        progress.setFont(HudStyle.labelFont());
        progress.setForeground(HudStyle.light());
        layout.stats(gold, lives, shards, progress, wave, score);
        layout.wave(state, preview, start, pause, speed);
        layout.tools(inventoryButton, save, load, musicButton);
        layout.context(selected);
        inventory.setVisible(false);
        if (run != null) layout.context(inventory);
        musicButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) { inspect("Music (B)"); }

            @Override
            public void mouseExited(MouseEvent event) { inspect(null); }
        });
        musicButton.getAccessibleContext().setAccessibleName("Music");
        layout.message(message);
    }

    /** Paints the panel texture, divider and message box. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        layout.background(g);
    }

    void connectPreview(JPanel battle) {
        previewFocus = new PreviewFocus(world, preview, mapPanel, this, battle);
        battle.registerKeyboardAction(event -> toggleInventory(), KeyStroke.getKeyStroke("I"),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inventoryButton.addActionListener(event -> toggleInventory());
        inventory.bind("ESCAPE", () -> closeInventory(true));
        inventory.bind("SPACE", () -> { if (canCall()) { closeInventory(true); mapPanel.startWave(); } });
        inventory.bind("F", this::toggleSpeed);
        mapPanel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) { closeInventory(false); }
        });
    }

    boolean canCall() {
        synchronized (world) {
            if (world.getState() == GameState.PAUSED) message.setText("Resume the battle to call a wave.");
            return world.getState() == GameState.BUILD;
        }
    }

    private void toggleInventory() {
        if (inventory.isVisible()) closeInventory(true);
        else synchronized (world) {
            showInventory(run.getDifficulty(), run.getUnlocked(), run.getRelics());
        }
    }

    void showInventory(Difficulty difficulty, List<TowerType> types, List<Relic> relics) {
        synchronized (world) {
            mapPanel.closeMenus();
            inventory.updateSpent(world.getTowerActions().hasBuiltThisFloor());
        }
        if (previewFocus != null) previewFocus.cancel();
        selected.setVisible(false);
        inventory.setVisible(true);
        inventoryButton.setText("Close inventory (I)");
        inventory.display(difficulty, types, relics);
    }

    private void closeInventory(boolean returnFocus) {
        if (!inventory.isVisible()) return;
        inventory.setVisible(false);
        selected.setVisible(true);
        inventoryButton.setText("Run inventory (I)");
        if (returnFocus && mapPanel.isShowing()) mapPanel.requestFocusInWindow();
        updateMessage();
    }

    void connectControls(GamePanel panel, GameLoop gameLoop, Consumer<Boolean> ended) {
        mapPanel = panel;
        gameEnded = run == null ? victory -> panel.recordScore() : ended;
        loop = gameLoop;
        save.addActionListener(event -> panel.saveGame());
        load.addActionListener(event -> panel.loadGame());
        start.addActionListener(event -> {
            if (run != null && inventory.isVisible()) closeInventory(true);
            panel.startWave();
        });
        pause.addActionListener(event -> panel.togglePause());
        musicButton.addActionListener(event -> toggleMusic());
        speed.addActionListener(event -> toggleSpeed());
        refresh();
    }

    /** Starts the HUD clock when a displayed battle attaches to its window. */
    @Override
    public void addNotify() {
        super.addNotify();
        refreshTimer.start();
    }

    /** Stops the HUD clock when the frame removes this battle. */
    @Override
    public void removeNotify() {
        refreshTimer.stop();
        super.removeNotify();
    }

    void toggleMusic() {
        synchronized (world) {
            if (run == null || world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) applyMusic();
            else orders.submit(CommandAction.MUSIC, this::applyMusic);
        }
    }

    private void applyMusic() {
        music.setMuted(!music.isMuted());
        musicButton.setStruck(music.isMuted());
        String problem = music.getProblem();
        showMessage(problem != null ? problem : (music.isMuted() ? "Music off." : "Music on."));
    }

    void toggleSpeed() {
        if (run == null) loop.setSpeedMultiplier(loop.getSpeedMultiplier() == 1 ? 2 : 1);
        else synchronized (world) {
            if (world.getState() == GameState.PAUSED) message.setText("Resume the battle to change speed.");
            else orders.send(CommandAction.SPEED, "Speed changed.");
        }
    }

    void showMessage(String text) {
        battleMessage = text;
        updateMessage();
    }

    void inspect(String text) { inspection = text; updateMessage(); }

    private void updateMessage() {
        String text = inspection != null ? inspection : inventory.isVisible() ? inventory.description() : battleMessage;
        synchronized (world) {
            if (text.equals(buildHint)) {
                if (world.getState() == GameState.PAUSED) text = run == null ? "Esc resumes. R restarts."
                        : "Arrows inspect. I opens inventory. Esc resumes.";
                else if (world.getState() == GameState.WAVE) text = run == null ? "Select a tower to inspect. Esc pauses. R restarts."
                        : "Select a tower to inspect. Esc pauses.";
            }
        }
        if (!text.equals(message.getText())) message.setText(text);
    }

    void showBuildHint() { showMessage(buildHint); }

    void refresh() {
        synchronized (world) {
            GameState phase = world.getState();
            if (phase != lastPhase) { lastPhase = phase; updateMessage(); }
            gold.setValue(Integer.toString(world.getPlayer().getGold()));
            lives.setValue(Integer.toString(world.getPlayer().getLives()));
            wave.setValue(world.getCurrentWave() + " / " + world.getTotalWaves());
            if (run != null) {
                ClimbMusic.battle(music, run, world);
                inventory.updateSpent(world.getTowerActions().hasBuiltThisFloor());
                shards.setValue(Integer.toString(run.getShards()));
                String[] acts = {"Act I", "Act II", "Act III", "Summit"};
                layout.progress(progress, acts[run.getAct().ordinal()] + " · Floor " + run.getFloor()
                        + "/" + RunConfig.floors() + " · Wave " + preview.waveNumber() + "/" + world.getTotalWaves());
            }
            score.setValue(Integer.toString(world.getPlayer().getScore()));
            state.repaint();
            if (previewFocus != null) previewFocus.waveChanged();
            preview.repaint();
            int multiplier = run == null ? loop.getSpeedMultiplier() : run.getCommands().getSpeedMultiplier();
            speed.setText("Speed: " + multiplier + "x (F)");
            if (run != null && phase == GameState.BUILD) start.setText("Call · +" + world.getCallBonus() + " gold (Space)");
            Tower tower = phase == GameState.BUILD || phase == GameState.WAVE || (run != null && phase == GameState.PAUSED)
                    ? mapPanel.getSelectedTower() : null;
            selected.showTower(tower, tower == null ? 0 : world.getTowerActions().getInspectionRefund(tower));
            speed.setEnabled(run == null || phase != GameState.PAUSED);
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
    public void onEnemyKilled(Enemy enemy) { }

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
    public void onBlast(double x, double y) { }
}
