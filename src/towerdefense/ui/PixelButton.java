/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Paints the side panel controls in their current button state.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.JButton;

final class PixelButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final Color FACE = new Color(232, 213, 163);
    private static final Color HOVER = new Color(245, 230, 188);
    private static final Color SHADE = new Color(184, 155, 99);
    private static final Color DISABLED = new Color(140, 131, 114);
    private static final Color DISABLED_TEXT = new Color(96, 88, 76);

    PixelButton(String label) {
        super(label);
        setFocusable(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(HudStyle.labelFont());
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
        g.setColor(isEnabled() ? HudStyle.outline() : DISABLED_TEXT);
        g.setFont(getFont());
        int x = (getWidth() - g.getFontMetrics().stringWidth(getText())) / 2;
        g.drawString(getText(), x, HudStyle.baseline(g, getHeight()) + (pressed ? 1 : 0));
    }
}
