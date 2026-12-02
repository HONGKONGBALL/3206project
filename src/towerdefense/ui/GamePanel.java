/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Handles map controls and draws the game, placement preview and results.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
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
import java.util.Collection;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.Renderable;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final World world;
    private final SidePanel sidePanel;
    private TowerType buildType;
    private Point hoveredTile;

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world, SidePanel sidePanel) {
        this.world = world;
        this.sidePanel = sidePanel;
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
                handlePress(event);
            }

            /** Tracks the tile beneath the pointer. */
            @Override
            public void mouseMoved(MouseEvent event) {
                hoveredTile = tileAt(event);
            }

            /** Tracks the pointer while a button is held. */
            @Override
            public void mouseDragged(MouseEvent event) {
                hoveredTile = contains(event.getPoint()) ? tileAt(event) : null;
            }

            /** Clears the preview when the pointer leaves the map. */
            @Override
            public void mouseExited(MouseEvent event) {
                hoveredTile = null;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private Point tileAt(MouseEvent event) {
        return new Point(Math.floorDiv(event.getX(), GameConfig.TILE_SIZE),
                Math.floorDiv(event.getY(), GameConfig.TILE_SIZE));
    }

    private void handlePress(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            cancelBuild();
        } else if (SwingUtilities.isLeftMouseButton(event) && buildType != null) {
            Point tile = tileAt(event);
            synchronized (world) {
                try {
                    world.placeTower(buildType, tile.x, tile.y);
                    sidePanel.showMessage(buildType.getDisplayName() + " tower built.");
                } catch (GameException e) {
                    sidePanel.showMessage(e.getMessage());
                }
            }
        }
    }

    private void handleKey(int key) {
        if (key == KeyEvent.VK_1) {
            beginBuild();
        } else if (key == KeyEvent.VK_ESCAPE) {
            cancelBuild();
        } else if (key == KeyEvent.VK_SPACE) {
            startWave();
        } else if (key == KeyEvent.VK_P) {
            togglePause();
        } else if (key == KeyEvent.VK_R) {
            synchronized (world) {
                if (world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) {
                    world.restart();
                    buildType = null;
                    sidePanel.showMessage("Build on grass, then start the wave.");
                }
            }
        }
    }

    void beginBuild() {
        synchronized (world) {
            if (world.getState() == GameState.BUILD || world.getState() == GameState.WAVE) {
                buildType = TowerType.ARROW;
                sidePanel.showMessage("Press a grass tile to build an Arrow tower. Esc cancels.");
            }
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
        }
    }

    private void cancelBuild() {
        buildType = null;
        sidePanel.showMessage("Build cancelled.");
    }

    /** Paints the map, objects and overlays from the same simulation frame. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        synchronized (world) {
            world.getMap().render(g);
            renderAll(g, world.getTowers());
            renderAll(g, world.getEnemies());
            renderAll(g, world.getProjectiles());
            drawBuildPreview(g);
            drawStateOverlay(g);
        }
    }

    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }

    private void drawBuildPreview(Graphics2D g) {
        GameState state = world.getState();
        if (buildType == null || hoveredTile == null || (state != GameState.BUILD && state != GameState.WAVE)) {
            return;
        }
        int size = GameConfig.TILE_SIZE;
        int x = hoveredTile.x * size;
        int y = hoveredTile.y * size;
        int radius = (int) Math.round(buildType.getRange() * size);
        boolean valid = world.canPlace(hoveredTile.x, hoveredTile.y);
        g.setColor(valid ? new Color(0, 160, 60, 45) : new Color(210, 35, 45, 45));
        g.fillOval(x + size / 2 - radius, y + size / 2 - radius, 2 * radius, 2 * radius);
        g.setColor(valid ? new Color(0, 160, 60, 115) : new Color(210, 35, 45, 115));
        g.fillRect(x, y, size, size);
        g.setStroke(new BasicStroke(2f));
        g.setColor(valid ? new Color(0, 110, 35) : new Color(180, 20, 32));
        g.drawOval(x + size / 2 - radius, y + size / 2 - radius, 2 * radius, 2 * radius);
        g.drawRect(x, y, size, size);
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
