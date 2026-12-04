/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Draws pause controls and locates their clickable areas.
 */
package towerdefense.ui;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/** Map overlay controls shared by painting and pointer input. */
enum PauseMenu {
    RESUME;

    private static final int TITLE_SCALE = 5;
    private static final int BUTTON_SCALE = 2;
    private static final int GAP = 20;
    private static final BufferedImage TITLE = PixelFont.render("Paused", TitlePanel.LOGO_STYLE);
    private static final BufferedImage LABEL = PixelFont.render("Resume (Esc)", TitlePanel.PLAQUE_STYLE);

    /** Returns this button's bounds on the map panel, in the panel's own (unscaled) pixels. */
    Rectangle bounds(JPanel map) {
        Dimension size = PixelPlaque.size(LABEL, BUTTON_SCALE);
        int y = top(map) + TITLE.getHeight() * TITLE_SCALE + GAP;
        return new Rectangle(centred(map, size.width), y, size.width, size.height);
    }

    /** Draws the title and the Resume plaque on one vertical centre line; the plaque lights up under the mouse. */
    static void draw(Graphics2D g, JPanel map, Point mouse) {
        PixelFont.draw(g, TITLE, centred(map, TITLE.getWidth() * TITLE_SCALE), top(map), TITLE_SCALE);
        Rectangle box = RESUME.bounds(map);
        PixelPlaque.paint(g, LABEL, BUTTON_SCALE, box.x, box.y, box.width, box.height,
                mouse != null && box.contains(mouse), false);
    }

    /** Returns the left edge that centres a width on the panel. */
    private static int centred(JPanel map, int width) {
        return (map.getWidth() - width) / 2;
    }

    /** Returns the top of the title so the title and plaque together sit in the middle of the panel. */
    private static int top(JPanel map) {
        int height = TITLE.getHeight() * TITLE_SCALE + GAP + PixelPlaque.size(LABEL, BUTTON_SCALE).height;
        return (map.getHeight() - height) / 2;
    }
}
