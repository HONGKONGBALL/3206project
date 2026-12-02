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

final class HudStyle {
    private static final Color FILL = new Color(20, 16, 12, 170);
    private static final Color BORDER = new Color(112, 92, 66);
    private static final Color LIGHT = new Color(245, 238, 220);
    private static final Color DIM = new Color(196, 184, 160);
    private static final Color OUTLINE = new Color(40, 28, 18);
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
