/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shares box painting and typography across the side panel.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.climb.run.Relic;

final class HudStyle {
    private static final Color FILL = new Color(20, 16, 12, 170);
    private static final Color BORDER = new Color(112, 92, 66);
    private static final Color LIGHT = new Color(245, 238, 220);
    private static final Color DIM = new Color(196, 184, 160);
    private static final Color OUTLINE = new Color(40, 28, 18);
    private static final Color VEIL = new Color(0, 0, 0, GameConfig.CLIMB_VEIL_ALPHA);
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    private static final Font VALUE = LABEL.deriveFont(14f);
    private static final Font HEADER = LABEL.deriveFont(10f);

    private HudStyle() {
    }

    static void box(Graphics g, int x, int y, int width, int height) {
        g.setColor(FILL);
        g.fillRoundRect(x, y, width, height, 6, 6);
        g.setColor(BORDER);
        g.drawRoundRect(x, y, width - 1, height - 1, 6, 6);
    }

    static void value(Graphics g) {
        g.setFont(VALUE);
        g.setColor(LIGHT);
    }

    static void header(Graphics g) {
        g.setFont(HEADER);
        g.setColor(DIM);
    }

    static void climbBackground(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Sprite.TITLE.drawInto(g, 0, 0, width, height);
        g.setColor(VEIL);
        g.fillRect(0, 0, width, height);
    }

    static void centered(Graphics g, String text, int width, int y) {
        g.drawString(text, (width - g.getFontMetrics().stringWidth(text)) / 2, y);
    }

    static int relicRowWidth(List<Relic> relics) {
        return Math.max(0, relics.size() * (GameConfig.CLIMB_RELIC_ICON + GameConfig.CLIMB_ICON_GAP)
                - GameConfig.CLIMB_ICON_GAP);
    }

    static void relicRow(Graphics2D g, List<Relic> relics, int x, int y) {
        int size = GameConfig.CLIMB_RELIC_ICON;
        for (Relic relic : relics) {
            relic.getIcon().drawInto(g, x, y, size, size);
            x += size + GameConfig.CLIMB_ICON_GAP;
        }
    }

    static Font labelFont() {
        return LABEL;
    }

    static Color light() {
        return LIGHT;
    }

    static Color dim() {
        return DIM;
    }

    static Color outline() {
        return OUTLINE;
    }

    static Color fill() {
        return FILL;
    }

    static int baseline(Graphics g, int height) {
        FontMetrics metrics = g.getFontMetrics();
        return (height - metrics.getHeight()) / 2 + metrics.getAscent();
    }
}
