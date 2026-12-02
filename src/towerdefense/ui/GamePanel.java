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
import java.awt.RenderingHints;
import java.util.Collection;
import javax.swing.JPanel;
import towerdefense.core.GameConfig;
import towerdefense.core.Player;
import towerdefense.core.World;
import towerdefense.entity.Renderable;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final World world;

    /** Sizes the drawing area to fit every tile of the world. */
    public GamePanel(World world) {
        this.world = world;
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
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
            renderAll(g, world.getEnemies());
            drawResources(g, world.getPlayer());
        }
    }

    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }

    private void drawResources(Graphics2D g, Player player) {
        // Temporary until the side panel displays the player's resources.
        String text = "Lives: " + player.getLives() + "  Gold: " + player.getGold();
        FontMetrics metrics = g.getFontMetrics();
        int padding = 5;
        int width = metrics.stringWidth(text) + 2 * padding;
        int left = getWidth() - width - padding;
        g.setColor(new Color(38, 54, 45));
        g.fillRoundRect(left, padding, width, metrics.getHeight() + 2 * padding, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(text, left + padding, 2 * padding + metrics.getAscent());
    }
}
