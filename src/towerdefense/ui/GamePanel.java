/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws the map, game objects and the player's current resources.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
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
import towerdefense.core.Player;
import towerdefense.core.World;
import towerdefense.entity.Renderable;
import towerdefense.entity.enemy.Grunt;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String KEY_HINT = "1 Build Arrow   |   Esc or right-click Cancel   |   G Add Grunt";
    private final World world;
    private TowerType buildType;
    private Point hoveredTile;
    private String message = "";

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world) {
        this.world = world;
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
            /** Returns keyboard focus to the map. */
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
            }

            /** Places a tower or cancels building. */
            @Override
            public void mouseClicked(MouseEvent event) {
                handleClick(event);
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

    private void handleClick(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            cancelBuild();
        } else if (SwingUtilities.isLeftMouseButton(event) && buildType != null) {
            Point tile = tileAt(event);
            synchronized (world) {
                try {
                    world.placeTower(buildType, tile.x, tile.y);
                    message = buildType.getDisplayName() + " tower built.";
                } catch (GameException e) {
                    message = e.getMessage();
                }
            }
        }
    }

    private void handleKey(int key) {
        if (key == KeyEvent.VK_1) {
            buildType = TowerType.ARROW;
            message = "Click grass to build an " + buildType.getDisplayName()
                    + " tower for " + buildType.getCost() + " gold.";
        } else if (key == KeyEvent.VK_ESCAPE) {
            cancelBuild();
        } else if (key == KeyEvent.VK_G) {
            // Temporary M2 control until wave spawning arrives in M3.
            synchronized (world) {
                world.addEnemy(new Grunt(world.getMap().getRoute(), GameConfig.FIRST_WAVE));
            }
            message = "Grunt added.";
        }
    }

    private void cancelBuild() {
        buildType = null;
        message = "Build cancelled.";
    }

    /** Paints the terrain, enemies and resource text from the same simulation frame. */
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
            drawResources(g, world.getPlayer());
        }
    }

    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }

    private void drawBuildPreview(Graphics2D g) {
        if (buildType == null || hoveredTile == null) {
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
    }

    private void drawResources(Graphics2D g, Player player) {
        // Temporary until the side panel displays resources, messages and controls.
        String text = "Lives: " + player.getLives() + "  Gold: " + player.getGold()
                + "  Score: " + player.getScore();
        FontMetrics metrics = g.getFontMetrics();
        int padding = 5;
        int width = Math.max(metrics.stringWidth(KEY_HINT), metrics.stringWidth(message));
        width = Math.max(width, metrics.stringWidth(text)) + 2 * padding;
        int lines = message.isEmpty() ? 2 : 3;
        int left = getWidth() - width - padding;
        g.setColor(new Color(38, 54, 45));
        g.fillRoundRect(left, padding, width, lines * metrics.getHeight() + 2 * padding, 8, 8);
        g.setColor(Color.WHITE);
        int baseline = 2 * padding + metrics.getAscent();
        g.drawString(text, left + padding, baseline);
        if (!message.isEmpty()) {
            baseline += metrics.getHeight();
            g.drawString(message, left + padding, baseline);
        }
        g.drawString(KEY_HINT, left + padding, baseline + metrics.getHeight());
    }
}
