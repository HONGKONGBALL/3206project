/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays a resource icon and its current value.
 */
package towerdefense.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import towerdefense.entity.Sprite;

final class StatChip extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int VALUE_X = 28;
    private static final int RIGHT_PAD = 3;
    private final Sprite icon;
    private String value = "";

    StatChip(Sprite icon) {
        this.icon = icon;
    }

    void setValue(String text) {
        if (!value.equals(text)) {
            value = text;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        HudStyle.box(g, 0, 0, getWidth(), getHeight());
        icon.drawInto((Graphics2D) g, 4, 3, 20, 20);
        HudStyle.value(g);
        int available = getWidth() - VALUE_X - RIGHT_PAD;
        int width = g.getFontMetrics().stringWidth(value);
        if (getWidth() < towerdefense.core.GameConfig.SIDE_PANEL_WIDTH / 3 && width > available) {
            g.setFont(g.getFont().deriveFont(g.getFont().getSize2D() * available / width));
        }
        g.drawString(value, VALUE_X, HudStyle.baseline(g, getHeight()));
    }
}
