/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shows build choices and their ranges beside a grass tile.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.List;
import java.util.function.LongSupplier;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.tower.TowerType;

/** The tower choices for an empty tile. */
final class BuildMenu extends MapMenu<TowerType> {
    private static final int RADIUS = 22;
    private static final int SPACING = 54;
    private static final int MARGIN = 27;
    private static final long OPEN_NANOS = 120_000_000L;
    private final List<TowerType> options;
    private final int columns;
    private final LongSupplier clock;
    private long openedAt;

    private TowerType hovered;
    private final World world;

    BuildMenu(World world) {
        this(world, System::nanoTime);
    }

    BuildMenu(World world, LongSupplier clock) {
        this.clock = clock;
        options = world.getBuildTypes();
        columns = Math.min(ClimbMapLayout.buildColumns(), options.size());
        this.world = world;
    }

    @Override
    void open(Point tile) {
        super.open(tile);
        hovered = null;
        openedAt = clock.getAsLong();
    }

    private Point center(TowerType option) {
        int index = options.indexOf(option);
        int span = (columns - 1) * SPACING;
        int height = ((options.size() - 1) / columns) * SPACING;
        int first = getTile().x * TILE + TILE / 2 - span / 2;
        first = Math.max(MARGIN, Math.min(first, world.getMap().cols() * TILE - MARGIN - span));
        int y = getTile().y * TILE - MARGIN - height;
        if (y < MARGIN) {
            y = (getTile().y + 1) * TILE + MARGIN;
        }
        y = Math.max(MARGIN, Math.min(y, world.getMap().rows() * TILE - MARGIN - height));
        return new Point(first + index % columns * SPACING, y + index / columns * SPACING);
    }

    private double optionScale(TowerType option) {
        double progress = Math.min(1.0, (clock.getAsLong() - openedAt) / (double) OPEN_NANOS);
        return (0.6 + 0.4 * progress) * (option == hovered ? 1.1 : 1.0);
    }

    @Override
    TowerType optionAt(Point pixel) {
        if (getTile() != null && pixel != null) {
            for (TowerType option : options) {
                if (center(option).distance(pixel) <= RADIUS * optionScale(option)) {
                    return option;
                }
            }
        }
        return null;
    }

    void draw(Graphics2D g, int gold, Point pointer) {
        if (getTile() == null) {
            return;
        }
        hovered = displayed(pointer);
        g.setStroke(new BasicStroke(2f));
        drawRanges(g, hovered);
        g.setColor(Color.WHITE);
        g.drawRect(getTile().x * TILE + 1, getTile().y * TILE + 1, TILE - 2, TILE - 2);
        for (TowerType option : options) {
            drawDisc(g, option, gold);
        }
    }

    private void drawDisc(Graphics2D graphics, TowerType option, int gold) {
        Graphics2D g = (Graphics2D) graphics.create();
        Point center = center(option);
        g.translate(center.x, center.y);
        double scale = optionScale(option);
        g.scale(scale, scale);
        g.setColor(new Color(28, 35, 33, 228));
        g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        g.setColor(Color.WHITE);
        drawIcon(g, option);
        boolean affordable = gold >= cost(option);
        if (!affordable) {
            g.setColor(new Color(15, 18, 18, 145));
            g.fillOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        }
        g.setColor(option == hovered ? Color.WHITE : Color.LIGHT_GRAY);
        g.setStroke(new BasicStroke(option == hovered ? 2.5f : 1.5f));
        g.drawOval(-RADIUS, -RADIUS, 2 * RADIUS, 2 * RADIUS);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 10f));
        g.drawString(keyLabel(option), -15, -6);
        g.setColor(affordable ? Color.WHITE : new Color(255, 130, 130));
        String label = caption(option);
        if (g.getFontMetrics().stringWidth(label) > 34) {
            g.setFont(g.getFont().deriveFont(8f));
        }
        g.drawString(label, -g.getFontMetrics().stringWidth(label) / 2, 15);
        g.dispose();
    }

    private void drawRanges(Graphics2D g, TowerType hovered) {
        if (hovered != null) {
            drawRange(g, world.getBuildRange(hovered, getTile().x, getTile().y), false);
            if (hovered.stats().minimum() > 0) {
                drawRange(g, hovered.stats().minimum(), true);
            }
        }
    }

    void drawIcon(Graphics2D g, TowerType type) {
        type.getBaseSprite().draw(g, 0, -3.0 / GameConfig.TILE_SIZE, 0, 0.52);
        type.getTurretSprite().draw(g, 0, -3.0 / GameConfig.TILE_SIZE, 0, 0.52);
    }

    String keyLabel(TowerType type) {
        return Integer.toString(world.getBuildTypes().indexOf(type) + 1);
    }

    String caption(TowerType type) {
        return world.getBuildCost(type) + "g";
    }

    int cost(TowerType type) {
        return world.getBuildCost(type);
    }
}
