/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws pause controls and locates their clickable areas.
 */
package towerdefense.ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JPanel;

/** Map overlay controls shared by painting and pointer input. */
enum PauseMenu {
    RESUME, RESTART;

    /** Returns this button's bounds on the current map. */
    Rectangle bounds(JPanel map) {
        int x = map.getWidth() / 2 + (this == RESUME ? -154 : 4);
        return new Rectangle(x, map.getHeight() / 2, 150, 28);
    }

    /** Draws the title and controls for the current battle mode. */
    static void draw(Graphics2D g, JPanel map, boolean climb) {
        int middle = map.getHeight() / 2;
        HudStyle.centered(g, "PAUSED", map.getWidth(), middle - 10);
        HudStyle.value(g);
        RESUME.drawButton(g, map, "Resume (Esc)");
        if (!climb) RESTART.drawButton(g, map, "Restart (R)");
    }

    private void drawButton(Graphics2D g, JPanel map, String text) {
        Rectangle box = bounds(map);
        HudStyle.box(g, box.x, box.y, box.width, box.height);
        g.setColor(HudStyle.light());
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, box.x + (box.width - width) / 2, box.y + HudStyle.baseline(g, box.height));
    }
}
