/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Paints the side panel controls in their current button state.
 */
package towerdefense.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import towerdefense.entity.Sprite;

final class PixelButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final Color FACE = new Color(232, 213, 163);
    private static final Color HOVER = new Color(245, 230, 188);
    private static final Color SHADE = new Color(184, 155, 99);
    private static final Color DISABLED = new Color(140, 131, 114);
    private static final Color DISABLED_TEXT = new Color(96, 88, 76);

    private static final int ICON_SIZE = 18;
    private static final int FOCUS_INSET = 4;
    private static final Color STRIKE = new Color(200, 40, 40);
    private final Sprite sprite;
    private boolean struck;

    PixelButton(String label) {
        this(label, null);
    }

    PixelButton(Sprite sprite) {
        this("", sprite);
    }

    private PixelButton(String label, Sprite sprite) {
        super(label);
        this.sprite = sprite;
        setFocusable(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(HudStyle.labelFont());
    }

    void setStruck(boolean struck) {
        this.struck = struck;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        boolean pressed = getModel().isPressed() && getModel().isArmed();
        g.setColor(HudStyle.outline());
        g.fillRect(0, 0, getWidth(), getHeight());
        Color face = getModel().isRollover() ? HOVER : FACE;
        g.setColor(isEnabled() ? face : DISABLED);
        g.fillRect(2, 2, getWidth() - 4, getHeight() - 4);
        if (!pressed) {
            g.setColor(SHADE);
            g.fillRect(2, getHeight() - 5, getWidth() - 4, 3);
        }
        if (isFocusOwner()) {
            g.setColor(HudStyle.outline());
            g.drawRect(FOCUS_INSET, FOCUS_INSET, getWidth() - 2 * FOCUS_INSET - 1,
                    getHeight() - 2 * FOCUS_INSET - 1);
        }
        if (sprite != null) {
            drawIcon((Graphics2D) g);
            return;
        }
        g.setColor(isEnabled() ? HudStyle.outline() : DISABLED_TEXT);
        g.setFont(getFont());
        int x = (getWidth() - g.getFontMetrics().stringWidth(getText())) / 2;
        g.drawString(getText(), x, HudStyle.baseline(g, getHeight()) + (pressed ? 1 : 0));
    }

    private void drawIcon(Graphics2D g) {
        int x = (getWidth() - ICON_SIZE) / 2;
        int y = (getHeight() - ICON_SIZE) / 2;
        sprite.drawInto(g, x, y, ICON_SIZE, ICON_SIZE);
        if (struck) {
            g.setColor(STRIKE);
            g.setStroke(new BasicStroke(2));
            g.drawLine(x, y + ICON_SIZE - 1, x + ICON_SIZE - 1, y);
        }
    }
}
