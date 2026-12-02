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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.io.SaveData;
import towerdefense.io.SaveGameStore;
import towerdefense.core.GameConfig;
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
    private Point pointer;
    private final BattlePainter painter;

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world, SidePanel sidePanel) {
        this(world, sidePanel, false);
    }

    GamePanel(World world, SidePanel sidePanel, boolean climb) {
        this.climb = climb;
        this.world = world;
        this.sidePanel = sidePanel;
        menu = new BuildMenu(world);
        towerMenu = new TowerMenu(world);
        painter = new BattlePainter(world, menu, towerMenu, scores, climb);
        setBackground(MAP_BACKGROUND);
        setFocusable(true);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        installMouseControls();
        addKeyListener(new KeyAdapter() {
            /** Handles the map's keyboard controls. */
            @Override
            public void keyPressed(KeyEvent event) {
                handleKey(event.getKeyCode());
            }
        });
    }

    private void installMouseControls() {
        MouseAdapter mouse = new MouseAdapter() {
            /** Focuses the map and handles placement at the pressed tile. */
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                pointer = event.getPoint();
                handlePress(event);
            }

            /** Tracks the tile beneath the pointer. */
            @Override
            public void mouseMoved(MouseEvent event) {
                pointer = event.getPoint();
            }

            /** Tracks the pointer while a button is held. */
            @Override
            public void mouseDragged(MouseEvent event) {
                pointer = contains(event.getPoint()) ? event.getPoint() : null;
            }

            /** Clears the preview when the pointer leaves the map. */
            @Override
            public void mouseExited(MouseEvent event) {
                pointer = null;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    static Point tileAt(Point pointer) {
        return new Point(Math.floorDiv(pointer.x, GameConfig.TILE_SIZE),
                Math.floorDiv(pointer.y, GameConfig.TILE_SIZE));
    }

    private void handlePress(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            closeMenus();
        } else if (SwingUtilities.isLeftMouseButton(event)) {
            synchronized (world) {
                if (!buildingAllowed()) {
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

    private void handleKey(int key) {
        int index = key - KeyEvent.VK_1;
        java.util.List<TowerType> types = world.getBuildTypes();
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

    private boolean buildingAllowed() {
        return world.getState() == GameState.BUILD || world.getState() == GameState.WAVE;
    }

    Tower getSelectedTower() {
        return towerMenu.getSelected();
    }

    private void closeMenus() {
        menu.close();
        towerMenu.close();
    }

    private void selectTile(Point tile) {
        Tower tower = world.getTowerAt(tile.x, tile.y);
        if (tower == null) {
            openBuildMenu(tile);
        } else {
            menu.close();
            towerMenu.select(tower);
        }
    }

    private void openBuildMenu(Point tile) {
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

    void recordScore() {
        int score;
        int waves;
        synchronized (world) {
            score = world.getPlayer().getScore();
            waves = world.getStats().getWavesCleared();
        }
        try {
            scores.record(this, score, waves);
        } catch (GameException | IOException e) {
            sidePanel.showMessage("High scores: " + e.getMessage());
        }
    }

    void saveGame() {
        try {
            SaveData snapshot;
            synchronized (world) {
                snapshot = world.createSaveData();
            }
            SaveGameStore.save(new File(GameConfig.SAVE_FILE), snapshot);
            sidePanel.showMessage("Game saved.");
        } catch (GameException | IOException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    void loadGame() {
        synchronized (world) {
            if (world.getState() != GameState.BUILD) {
                sidePanel.showMessage("Loading requires the build phase.");
                return;
            }
        }
        try {
            SaveData snapshot = SaveGameStore.load(new File(GameConfig.SAVE_FILE));
            synchronized (world) {
                world.restore(snapshot);
                closeMenus();
                painter.clearRejection();
            }
            sidePanel.showMessage("Game loaded.");
        } catch (GameException | IOException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    void startWave() {
        synchronized (world) {
            if (world.getState() == GameState.BUILD) {
                world.startNextWave();
                sidePanel.showMessage("Wave " + world.getCurrentWave() + " started.");
            }
        }
    }

    void togglePause() {
        synchronized (world) {
            world.togglePause();
            closeMenus();
        }
    }

    /** Paints the map, objects and overlays from the same simulation frame. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        painter.draw((Graphics2D) graphics, this, pointer);
    }
}
