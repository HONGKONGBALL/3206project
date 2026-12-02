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
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.Collection;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.Renderable;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.exception.InvalidPlacementException;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color MAP_BACKGROUND = new Color(30, 53, 35);
    private final ScreenFeedback feedback = new ScreenFeedback();
    private final World world;
    private final SidePanel sidePanel;
    private final BuildMenu menu = new BuildMenu();
    private Point pointer;
    private Point rejectedTile;
    private long rejectedAt;
    private static final long REJECTION_NANOS = 300_000_000L;

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world, SidePanel sidePanel) {
        this.world = world;
        this.sidePanel = sidePanel;
        world.addListener(feedback);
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

    private Point tileUnderPointer() {
        return new Point(Math.floorDiv(pointer.x, GameConfig.TILE_SIZE),
                Math.floorDiv(pointer.y, GameConfig.TILE_SIZE));
    }

    private void handlePress(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            menu.close();
        } else if (SwingUtilities.isLeftMouseButton(event)) {
            synchronized (world) {
                if (!buildingAllowed()) {
                    return;
                }
                TowerType option = menu.optionAt(pointer);
                if (option == null) {
                    selectTile(tileUnderPointer());
                } else {
                    build(option);
                }
            }
        }
    }

    private void handleKey(int key) {
        int index = key - KeyEvent.VK_1;
        TowerType[] types = TowerType.values();
        if (index >= 0 && index < types.length) {
            synchronized (world) {
                if (buildingAllowed()) {
                    if (menu.getTile() == null && pointer != null) {
                        selectTile(tileUnderPointer());
                    }
                    if (menu.getTile() != null) {
                        build(types[index]);
                    }
                }
            }
        } else if (key == KeyEvent.VK_ESCAPE) {
            menu.close();
        } else if (key == KeyEvent.VK_SPACE) {
            startWave();
        } else if (key == KeyEvent.VK_P) {
            togglePause();
        } else if (key == KeyEvent.VK_R) {
            synchronized (world) {
                if (world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) {
                    world.restart();
                    menu.close();
                    rejectedTile = null;
                    sidePanel.showBuildHint();
                }
            }
        }
    }

    private boolean buildingAllowed() {
        return world.getState() == GameState.BUILD || world.getState() == GameState.WAVE;
    }

    private void selectTile(Point tile) {
        try {
            world.checkPlacement(tile.x, tile.y);
            menu.open(tile);
        } catch (InvalidPlacementException e) {
            menu.close();
            rejectedTile = tile;
            rejectedAt = System.nanoTime();
            sidePanel.showMessage(e.getMessage());
        }
    }

    private void build(TowerType type) {
        Point tile = menu.getTile();
        try {
            world.placeTower(type, tile.x, tile.y);
            feedback.shake(GameConfig.BUILD_SHAKE_PX);
            sidePanel.showMessage(type.getDisplayName() + " tower built.");
            menu.close();
        } catch (GameException e) {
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
            menu.close();
        }
    }

    /** Paints the map, objects and overlays from the same simulation frame. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        synchronized (world) {
            AffineTransform original = g.getTransform();
            feedback.applyShake(g);
            world.getMap().render(g);
            renderAll(g, world.getTowers());
            renderAll(g, world.getEnemies());
            renderAll(g, world.getProjectiles());
            renderAll(g, world.getEffects());
            g.setTransform(original);
            feedback.drawFlash(g, getWidth(), getHeight());
            drawBuildControls(g);
            drawStateOverlay(g);
        }
    }

    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }

    private void drawBuildControls(Graphics2D g) {
        if (!buildingAllowed()) {
            menu.close();
            return;
        }
        int size = GameConfig.TILE_SIZE;
        if (menu.getTile() == null && pointer != null) {
            Point tile = tileUnderPointer();
            if (world.canPlace(tile.x, tile.y)) {
                g.setColor(new Color(255, 255, 255, 30));
                g.fillRect(tile.x * size, tile.y * size, size, size);
                g.setColor(new Color(255, 255, 255, 155));
                g.drawRect(tile.x * size, tile.y * size, size - 1, size - 1);
            }
        }
        if (rejectedTile != null) {
            double remaining = 1 - (System.nanoTime() - rejectedAt) / (double) REJECTION_NANOS;
            if (remaining > 0) {
                g.setColor(new Color(220, 35, 45, (int) (150 * remaining)));
                g.fillRect(rejectedTile.x * size, rejectedTile.y * size, size, size);
            } else {
                rejectedTile = null;
            }
        }
        menu.updateHover(pointer);
        menu.draw(g, world.getPlayer().getGold());
    }

    private void drawStateOverlay(Graphics2D g) {
        GameState state = world.getState();
        if (state == GameState.BUILD || state == GameState.WAVE) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(Font.BOLD, 32f));
        int middle = getHeight() / 2;
        if (state == GameState.PAUSED) {
            drawCentered(g, "PAUSED", middle);
            return;
        }
        drawCentered(g, state == GameState.VICTORY ? "VICTORY" : "GAME OVER", middle - 45);
        g.setFont(getFont().deriveFont(18f));
        drawCentered(g, "Score: " + world.getPlayer().getScore(), middle);
        drawCentered(g, "Waves cleared: " + world.getStats().getWavesCleared()
                + "    Kills: " + world.getStats().getKills(), middle + 30);
        drawCentered(g, "Press R to restart", middle + 75);
    }

    private void drawCentered(Graphics2D g, String text, int baseline) {
        int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, baseline);
    }
}
