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
        climb = run != null;
        orders = climb ? new BattleOrders(world, run, sidePanel::showMessage) : null;
        cursor = new MapCursor(world.getMap().getRoute().getTile(0));
        files = new BattleFiles(world, sidePanel);
        this.world = world;
        this.sidePanel = sidePanel;
        menu = new BuildMenu(world);
        towerMenu = climb ? new ClimbTowerMenu(world) : new TowerMenu(world);
        fusion = new FusionPicker(world, orders, sidePanel::showMessage);
        painter = new BattlePainter(world, menu, towerMenu, scores, climb);
        setBackground(MAP_BACKGROUND);
        setFocusable(true);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        new MapInput(this);
    }

    void pointer(Point pixel) { pointer = pixel; }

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
        synchronized (world) {
            checkWaveStart();
            if (fusion.active() && key != KeyEvent.VK_B && key != KeyEvent.VK_SPACE && key != KeyEvent.VK_F) {
                fusion.key(key);
                return;
            }
            if (climb && buildingAllowed() && getSelectedTower() == null && menu.getTile() == null) {
                if (cursor.move(key)) return;
                if (key == KeyEvent.VK_ENTER) {
                    selectTile(cursor.tile());
                    return;
                }
            }
            if (climb && key == KeyEvent.VK_ESCAPE && (menu.getTile() != null || getSelectedTower() != null)) {
                closeMenus();
                return;
            }
        }
        handleMapKey(key);
    }

    private void handleMapKey(int key) {
        int index = key - KeyEvent.VK_1;
        java.util.List<TowerType> types;
        synchronized (world) { types = world.getBuildTypes(); }
        if (index >= 0 && index < types.size()) {
            synchronized (world) {
                if (buildingAllowed()) {
                    if (menu.getTile() == null && pointer != null) {
                        openBuildMenu(tileAt(pointer));
                    }
                    if (menu.getTile() != null) {
                        build(types.get(index));
                    }
                }
            }
        } else if (key == KeyEvent.VK_ESCAPE) {
            togglePause();
        } else if (key == KeyEvent.VK_F) {
            sidePanel.toggleSpeed();
        } else if (key == KeyEvent.VK_SPACE) {
            startWave();
        } else if (!climb && key == KeyEvent.VK_K) {
            saveGame();
        } else if (!climb && key == KeyEvent.VK_L) {
            loadGame();
        } else if (!climb && key == KeyEvent.VK_R) {
            restartGame();
        } else {
            synchronized (world) {
                TowerMenu.Action action = TowerMenu.Action.fromKey(key);
                if (action != null && buildingAllowed() && getSelectedTower() != null) {
                    useTowerAction(action);
                }
            }
        }
    }

    private void restartGame() {
        synchronized (world) {
            GameState state = world.getState();
            if (scores.hasFinished() && (state == GameState.VICTORY || state == GameState.GAME_OVER)) {
                world.restart();
                scores.reset();
                closeMenus();
                painter.clearRejection();
                sidePanel.showBuildHint();
            }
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
        return towerMenu.getSelected();
    }

    private void closeMenus() {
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
        }
    }

    Point cursorTile() { return cursor.tile(); }

    private void openBuildMenu(Point tile) {
        cursor.select(tile);
        towerMenu.close();
        try {
            world.checkPlacement(tile.x, tile.y);
            menu.open(tile);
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
        Tower tower = getSelectedTower();
        String name = tower.getType().getDisplayName() + " tower";
        try {
            if (climb) {
                ((ClimbTowerMenu) towerMenu).handle(action, fusion, orders, sidePanel::showMessage);
                return;
            }
            if (action == TowerMenu.Action.MASTERY_A || action == TowerMenu.Action.MASTERY_B) return;
            if (action == TowerMenu.Action.UPGRADE) {
                world.upgradeTower(tower);
                sidePanel.showMessage(name + " upgraded to level " + tower.getLevel() + ".");
            } else if (action == TowerMenu.Action.FUSE) {
                world.fuseTower(tower);
                sidePanel.showMessage(tower.getType().getDisplayName() + " towers fused into an Elite tower.");
            } else if (action == TowerMenu.Action.SELL) {
                int refund = world.sellTower(tower);
                closeMenus();
                sidePanel.showMessage(name + " sold for " + refund + " gold.");
            } else if (towerMenu.isLocked(action)) {
                sidePanel.showMessage(tower.getType() == TowerType.ICE ? "Ice towers affect every enemy in range."
                        : "This tower uses automatic targeting.");
            } else {
                tower.cycleTargeting();
                sidePanel.showMessage("Targeting: " + tower.getTargeting().getDisplayLabel() + ".");
            }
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
            if (climb) orders.send(CommandAction.PAUSE, "Battle clock changed.");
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
            else fusion.cancel();
        }
    }
}
