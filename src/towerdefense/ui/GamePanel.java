/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Handles map controls and draws the game, placement preview and results.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.function.LongSupplier;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.exception.InvalidPlacementException;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color MAP_BACKGROUND = new Color(30, 53, 35);
    private final ScoreBoard scores = new ScoreBoard();
    private final World world;
    private final boolean climb;
    private final SidePanel sidePanel;
    private final BuildMenu menu;
    private final TowerMenu towerMenu;
    private final FusionPicker fusion;
    private final ClimbMapOptions options;
    private final BattleOrders orders;
    private final MapCursor cursor;
    private int lastWave;
    private Point pointer;
    private final BattlePainter painter;
    private final BattleFiles files;

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world, SidePanel sidePanel) {
        this(world, sidePanel, null);
    }

    GamePanel(World world, SidePanel sidePanel, ClimbRun run) {
        this(world, sidePanel, run, System::nanoTime);
    }

    GamePanel(World world, SidePanel sidePanel, ClimbRun run, LongSupplier animationNanos) {
        climb = run != null;
        orders = climb ? new BattleOrders(world, run, sidePanel::showMessage) : null;
        cursor = new MapCursor(world.getMap().getRoute().getTile(0));
        files = new BattleFiles(world, sidePanel);
        this.world = world;
        this.sidePanel = sidePanel;
        menu = new BuildMenu(world, animationNanos);
        towerMenu = climb ? new ClimbTowerMenu(world) : new TowerMenu(world);
        options = climb ? new ClimbMapOptions(world, menu, (ClimbTowerMenu) towerMenu, sidePanel::showMessage) : null;
        fusion = new FusionPicker(world, orders, sidePanel::showMessage);
        painter = new BattlePainter(world, menu, towerMenu, scores, climb, animationNanos);
        setBackground(MAP_BACKGROUND);
        setFocusable(true);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        new MapInput(this, sidePanel);
    }

    void pointer(Point pixel) {
        synchronized (world) {
            pointer = pixel;
            if (climb) options.describe(pixel);
        }
    }

    static Point tileAt(Point pointer) {
        return new Point(Math.floorDiv(pointer.x, GameConfig.TILE_SIZE),
                Math.floorDiv(pointer.y, GameConfig.TILE_SIZE));
    }

    void handlePress(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            synchronized (world) { closeMenus(); }
        } else if (SwingUtilities.isLeftMouseButton(event)) {
            synchronized (world) {
                checkWaveStart();
                if (!buildingAllowed()) {
                    if (world.getState() == GameState.PAUSED) {
                        if (PauseMenu.RESUME.bounds(this).contains(event.getPoint())) togglePause();
                        else if (!climb && PauseMenu.RESTART.bounds(this).contains(event.getPoint())) restartCampaign();
                        else if (climb) options.inspect(tileAt(pointer), cursor);
                    }
                    return;
                }
                if (fusion.active()) {
                    fusion.click(pointer);
                    return;
                }
                TowerType option = menu.optionAt(pointer);
                TowerMenu.Action action = towerMenu.optionAt(pointer);
                if (action != null) {
                    useTowerAction(action);
                } else if (option != null) {
                    build(option);
                } else {
                    selectTile(tileAt(pointer));
                }
            }
        }
    }

    void handleKey(int key) {
        if (key == KeyEvent.VK_R) {
            if (!climb) restartCampaign();
            return;
        }
        if (!climb && key == KeyEvent.VK_K) { saveGame(); return; }
        if (!climb && key == KeyEvent.VK_L) { loadGame(); return; }
        synchronized (world) {
            checkWaveStart();
            if (paused() && options.inspectKey(key, cursor)) return;
            if (climb && buildingAllowed() && options.navigate(key)) {
                pointer = null;
                return;
            }
            if (climb && buildingAllowed() && key == KeyEvent.VK_ENTER) {
                if (menu.getTile() != null) { build(menu.focus()); return; }
                if (towerMenu.getSelected() != null) { useTowerAction(towerMenu.focus()); return; }
            }
            if (fusion.active() && key != KeyEvent.VK_B && key != KeyEvent.VK_SPACE && key != KeyEvent.VK_F) {
                fusion.key(key);
                return;
            }
            if (climb && buildingAllowed() && towerMenu.getSelected() == null && menu.getTile() == null) {
                if (cursor.move(key)) return;
                if (key == KeyEvent.VK_ENTER) {
                    selectTile(cursor.tile());
                    return;
                }
            }
            if (climb && key == KeyEvent.VK_ESCAPE && (menu.getTile() != null || towerMenu.getSelected() != null)) {
                closeMenus();
                return;
            }
            handleMapKey(key);
        }
    }

    private boolean paused() { return climb && world.getState() == GameState.PAUSED; }

    private void handleMapKey(int key) {
        int index = key - KeyEvent.VK_1;
        if (index >= 0 && index < world.getBuildTypes().size() && buildingAllowed()) {
            if (menu.getTile() == null && pointer != null) openBuildMenu(tileAt(pointer));
            if (menu.getTile() != null) build(world.getBuildTypes().get(index));
        } else if (key == KeyEvent.VK_ESCAPE) togglePause();
        else if (key == KeyEvent.VK_F) sidePanel.toggleSpeed();
        else if (key == KeyEvent.VK_SPACE) startWave();
        else {
            TowerMenu.Action action = TowerMenu.Action.fromKey(key);
            if (action != null && buildingAllowed() && towerMenu.getSelected() != null) useTowerAction(action);
        }
    }

    private void restartCampaign() {
        synchronized (world) {
            if (!buildingAllowed() && world.getState() != GameState.PAUSED && !scores.hasFinished()) return;
            world.restart();
            scores.reset();
            closeMenus();
            painter.clearRejection();
            lastWave = 0;
            sidePanel.inspect(null);
            sidePanel.showBuildHint();
            sidePanel.showMessage("Restarted from wave 1.");
        }
    }

    private void checkWaveStart() {
        if (climb && lastWave != world.getCurrentWave()) {
            closeMenus();
            lastWave = world.getCurrentWave();
        }
    }

    private boolean buildingAllowed() {
        return world.getState() == GameState.BUILD || world.getState() == GameState.WAVE;
    }

    Tower getSelectedTower() {
        return climb ? world.getTowerAt(cursor.tile().x, cursor.tile().y) : towerMenu.getSelected();
    }

    void closeMenus() {
        menu.close();
        towerMenu.close();
        fusion.cancel();
    }

    private void selectTile(Point tile) {
        cursor.select(tile);
        Tower tower = world.getTowerAt(tile.x, tile.y);
        if (tower == null) {
            openBuildMenu(tile);
        } else {
            menu.close();
            towerMenu.select(tower);
            if (climb) options.first();
        }
    }

    Point cursorTile() { return cursor.tile(); }

    private void openBuildMenu(Point tile) {
        cursor.select(tile);
        towerMenu.close();
        try {
            world.checkPlacement(tile.x, tile.y);
            menu.open(tile);
            if (climb) options.first();
        } catch (InvalidPlacementException e) {
            closeMenus();
            painter.reject(tile);
            sidePanel.showMessage(e.getMessage());
        }
    }

    private void build(TowerType type) {
        Point tile = menu.getTile();
        if (climb) {
            orders.send(CommandAction.BUILD, type.getDisplayName() + " built.", type.name(), tile.x, tile.y);
            closeMenus();
            return;
        }
        try {
            world.placeTower(type, tile.x, tile.y);
            painter.towerBuilt();
            sidePanel.showMessage(type.getDisplayName() + " tower built.");
            closeMenus();
        } catch (GameException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    private void useTowerAction(TowerMenu.Action action) {
        try {
            towerMenu.handle(action, fusion, orders, sidePanel::showMessage);
        } catch (GameException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    void recordScore() { files.recordScore(this, scores); }

    void saveGame() { files.saveGame(); }

    void loadGame() {
        if (files.loadGame()) {
            closeMenus();
            painter.clearRejection();
        }
    }

    void startWave() {
        synchronized (world) {
            if (paused()) sidePanel.showMessage("Resume the battle to call a wave.");
            if (world.getState() == GameState.BUILD) {
                if (climb) {
                    orders.send(CommandAction.CALL, "Wave called.");
                    closeMenus();
                    return;
                }
                world.startNextWave();
                sidePanel.showMessage("Wave " + world.getCurrentWave() + " started.");
            }
        }
    }

    void togglePause() {
        synchronized (world) {
            if (climb) orders.submit(CommandAction.PAUSE, sidePanel::showBuildHint);
            else world.togglePause();
            closeMenus();
        }
    }

    /** Paints the map, objects and overlays from the same simulation frame. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        synchronized (world) {
            checkWaveStart();
            painter.draw((Graphics2D) graphics, this, pointer);
            if (buildingAllowed()) {
                if (climb && !fusion.active()) cursor.draw((Graphics2D) graphics);
                fusion.draw((Graphics2D) graphics);
            }
            else {
                fusion.cancel();
                if (paused()) cursor.draw((Graphics2D) graphics);
            }
        }
    }
}
