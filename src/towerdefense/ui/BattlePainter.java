/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws the battle, placement previews and outcome for the map panel.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.Collection;
import java.util.function.LongSupplier;
import javax.swing.JPanel;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.Renderable;
import towerdefense.entity.enemy.Enemy;

/** Paints the current battle and its interaction and outcome overlays. */
final class BattlePainter {
    private static final long REJECTION_NANOS = 300_000_000L;
    private final Ambience ambience;
    private final RouteHint routeHint;
    private final ScreenFeedback feedback;
    private final World world;
    private final LongSupplier clock;
    private final BuildMenu menu;
    private final TowerMenu towerMenu;
    private final ScoreBoard scores;
    private final boolean climb;
    private Point rejectedTile;
    private long rejectedAt;

    BattlePainter(World world, BuildMenu menu, TowerMenu towerMenu, ScoreBoard scores, boolean climb, LongSupplier clock) {
        this.clock = clock;
        ambience = new Ambience(clock);
        routeHint = new RouteHint(clock);
        feedback = new ScreenFeedback(clock);
        this.world = world;
        this.menu = menu;
        this.towerMenu = towerMenu;
        this.scores = scores;
        this.climb = climb;
        synchronized (world) {
            world.addListener(feedback);
        }
    }

    void reject(Point tile) {
        rejectedTile = tile;
        rejectedAt = clock.getAsLong();
    }

    void clearRejection() {
        rejectedTile = null;
    }

    void towerBuilt() {
        feedback.shake(GameConfig.BUILD_SHAKE_PX);
    }

    void draw(Graphics2D g, JPanel panel, Point pointer) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        synchronized (world) {
            AffineTransform original = g.getTransform();
            feedback.applyShake(g);
            world.getMap().render(g);
            if (world.getState() == GameState.BUILD && world.getCurrentWave() == 0) {
                routeHint.draw(g, world.getMap());
            }
            renderAll(g, world.getTowers());
            if (climb) {
                for (Enemy enemy : world.getEnemies()) ClimbActorMarks.draw(g, enemy);
            } else {
                renderAll(g, world.getEnemies());
            }
            world.getMap().renderForeground(g);
            renderAll(g, world.getProjectiles());
            renderAll(g, world.getEffects());
            ambience.draw(g, GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                    GameConfig.MAP_ROWS * GameConfig.TILE_SIZE);
            g.setTransform(original);
            feedback.drawFlash(g, panel.getWidth(), panel.getHeight());
            drawBuildControls(g, pointer);
            drawStateOverlay(g, panel);
        }
    }

    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }

    private void drawBuildControls(Graphics2D g, Point pointer) {
        if (world.getState() != GameState.WAVE && world.getState() != GameState.BUILD) {
            menu.close();
            towerMenu.close();
            return;
        }
        int size = GameConfig.TILE_SIZE;
        if (menu.getTile() == null && towerMenu.getSelected() == null && pointer != null) {
            Point tile = GamePanel.tileAt(pointer);
            if (world.canPlace(tile.x, tile.y)) {
                g.setColor(new Color(255, 255, 255, 30));
                g.fillRect(tile.x * size, tile.y * size, size, size);
                g.setColor(new Color(255, 255, 255, 155));
                g.drawRect(tile.x * size, tile.y * size, size - 1, size - 1);
            }
        }
        if (rejectedTile != null) {
            double remaining = 1 - (clock.getAsLong() - rejectedAt) / (double) REJECTION_NANOS;
            if (remaining > 0) {
                g.setColor(new Color(220, 35, 45, (int) (150 * remaining)));
                g.fillRect(rejectedTile.x * size, rejectedTile.y * size, size, size);
            } else {
                rejectedTile = null;
            }
        }
        int gold = world.getPlayer().getGold();
        menu.draw(g, gold, pointer);
        towerMenu.draw(g, gold, pointer);
    }

    private void drawStateOverlay(Graphics2D g, JPanel panel) {
        GameState state = world.getState();
        if (state == GameState.BUILD || state == GameState.WAVE) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, panel.getWidth(), panel.getHeight());
        g.setColor(Color.WHITE);
        g.setFont(panel.getFont().deriveFont(Font.BOLD, 32f));
        int middle = panel.getHeight() / 2;
        if (state == GameState.PAUSED) {
            HudStyle.centered(g, "PAUSED", panel.getWidth(), middle);
            return;
        }
        if (climb) {
            HudStyle.centered(g, state == GameState.VICTORY ? "FLOOR CLEARED" : "DEFEATED", panel.getWidth(), middle);
            return;
        }
        HudStyle.centered(g, state == GameState.VICTORY ? "VICTORY" : "GAME OVER", panel.getWidth(), 50);
        g.setFont(panel.getFont().deriveFont(18f));
        HudStyle.centered(g, "Score: " + world.getPlayer().getScore(), panel.getWidth(), 80);
        HudStyle.centered(g, "Waves cleared: " + world.getStats().getWavesCleared()
                + "    Kills: " + world.getStats().getKills(), panel.getWidth(), 105);
        scores.draw(g, panel.getWidth() / 2);
        HudStyle.centered(g, "Press R to restart", panel.getWidth(), panel.getHeight() - 28);
    }
}
