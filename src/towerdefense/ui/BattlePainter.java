/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws the battle, placement previews and outcome for the map panel.
 */
package towerdefense.ui;

import towerdefense.climb.enemy.SpireWarden;
import towerdefense.climb.enemy.Envoy;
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
    private final WallBreach breach;
    private final World world;
    private final LongSupplier clock;
    private final BuildMenu menu;
    private final ClimbTowerMenu towerMenu;
    private Point rejectedTile;
    private long rejectedAt;

    BattlePainter(World world, BuildMenu menu, ClimbTowerMenu towerMenu, LongSupplier clock) {
        this.clock = clock;
        ambience = new Ambience(clock);
        routeHint = new RouteHint(clock);
        feedback = new ScreenFeedback(clock);
        breach = new WallBreach(clock, world);
        this.world = world;
        this.menu = menu;
        this.towerMenu = towerMenu;
        synchronized (world) {
            world.addListener(feedback);
            world.addListener(breach);
        }
    }

    /** Lets the wall-breach cut-in hold the game loop while it plays. */
    void holdWith(java.util.function.LongConsumer hold) {
        breach.holdWith(hold);
    }

    WallBreach breach() {
        return breach;
    }

    void reject(Point tile) {
        rejectedTile = tile;
        rejectedAt = clock.getAsLong();
    }

    void draw(Graphics2D g, JPanel panel, Point pointer) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        synchronized (world) {
            AffineTransform original = g.getTransform();
            feedback.applyShake(g);
            breach.applyShake(g);
            world.getMap().render(g);
            if (world.getState() == GameState.BUILD && (world.getCurrentWave() == 0
                    || world.getCurrentWave() + 1 == world.getMap().phaseWave())) {
                routeHint.draw(g, world.getMap());
            }
            for (var trap : world.getMap().traps()) trap.draw(g, clock.getAsLong());
            breach.drawUnder(g, world.getMap());
            renderAll(g, world.getTowers());
            drawSeal(g);
            for (Enemy enemy : world.getEnemies()) ClimbActorMarks.draw(g, enemy, world.getMap().cols());
            world.getMap().renderForeground(g);
            renderAll(g, world.getProjectiles());
            renderAll(g, world.getEffects());
            ambience.draw(g, world.getMap().cols() * GameConfig.TILE_SIZE,
                    world.getMap().rows() * GameConfig.TILE_SIZE);
            breach.drawOver(g, world.getMap(), world.getMap().cols() * GameConfig.TILE_SIZE,
                    world.getMap().rows() * GameConfig.TILE_SIZE);
            g.setTransform(original);
            feedback.drawFlash(g, (int) (panel.getWidth() / world.getMap().scale()),
                    (int) (panel.getHeight() / world.getMap().scale()));
            drawBuildControls(g, pointer);
        }
    }

    private void drawSeal(Graphics2D g) {
        if (world.getMap().traps().isEmpty()) return;
        int size = GameConfig.TILE_SIZE;
        // The painted sigil on the courtyard dais (columns 13–17, rows 10–13) is centred at tile (15.5, 11.4).
        int centerX = (int) (15.5 * size);
        int centerY = (int) (11.4 * size);
        g.setColor(new Color(186, 109, 244));
        g.drawOval(centerX - size / 2, centerY - size / 2, size, size);
        for (Enemy enemy : world.getEnemies()) {
            if (!(enemy instanceof SpireWarden warden)) continue;
            int x = (int) (warden.getX() * size), y = (int) (warden.getY() * size);
            g.setColor(new Color(200, 110, 255));
            if (warden.executing()) {
                g.fillOval(centerX - size / 2, centerY - size / 2, size, size);
                var beam = (Graphics2D) g.create();
                beam.setStroke(new java.awt.BasicStroke(5));
                beam.drawLine(centerX, centerY, x, y);
                beam.dispose();
                g.setColor(Color.WHITE);
                g.drawLine(centerX, centerY, x, y);
            }
            for (Enemy escort : world.getEnemies())
                if (escort instanceof Envoy && escort.isAlive())
                    g.drawLine((int) (escort.getX() * size), (int) (escort.getY() * size), x, y);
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
        towerMenu.draw(g, pointer);
    }

    /** Veils the board outside play; mouse is in panel pixels (or null) and lights the pause controls. */
    void drawStateOverlay(Graphics2D g, JPanel panel, Point mouse) {
        GameState state = world.getState();
        if (state == GameState.BUILD || state == GameState.WAVE) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, panel.getWidth(), panel.getHeight());
        if (state == GameState.PAUSED) {
            PauseMenu.draw(g, panel, mouse);
            return;
        }
        g.setColor(Color.WHITE);
        g.setFont(panel.getFont().deriveFont(Font.BOLD, 32f));
        HudStyle.centered(g, state == GameState.VICTORY ? "FLOOR CLEARED" : "DEFEATED", panel.getWidth(),
                panel.getHeight() / 2);
    }
}
