/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Paints the pixel-art plaque shared by the title buttons and the pause overlay.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** A pixel-art plaque: dark rim, gold trim, plum face with a lit top row and a shaded base. */
final class PixelPlaque {
    private static final int PAD_X = 7;
    private static final int PAD_Y = 3;
    private static final int BASE = 2;
    private static final Color FACE = new Color(84, 44, 74);
    private static final Color FACE_HOVER = new Color(110, 60, 94);
    private static final Color LIT = new Color(132, 82, 114);
    private static final Color LIT_HOVER = new Color(160, 106, 140);
    private static final Color SHADE = new Color(52, 24, 48);

    private PixelPlaque() { }

    /** Returns the on-screen size of a plaque around a label drawn at a whole-number scale. */
    static Dimension size(BufferedImage label, int scale) {
        return new Dimension((label.getWidth() + 2 * PAD_X) * scale,
                (label.getHeight() + 2 * PAD_Y + BASE) * scale);
    }

    /** Paints a plaque filling the given box; a hovered plaque lightens and shows glints, a pressed one sinks. */
    static void paint(Graphics2D g, BufferedImage label, int scale, int x, int y, int width, int height,
                      boolean hover, boolean pressed) {
        Cells c = new Cells(g, scale, x, y);
        int w = width / scale;
        int h = height / scale;
        int top = pressed ? BASE : 0;
        int faceBottom = h - BASE;
        c.fill(TitlePanel.INK, 1, top, w - 2, h - top);
        c.fill(TitlePanel.INK, 0, top + 1, w, h - top - 2);
        c.fill(TitlePanel.TRIM, 1, top + 1, w - 2, h - top - 2);
        if (!pressed) c.fill(SHADE, 2, faceBottom - 1, w - 4, BASE);
        c.fill(hover ? FACE_HOVER : FACE, 2, top + 2, w - 4, faceBottom - top - 3);
        c.fill(hover ? LIT_HOVER : LIT, 2, top + 2, w - 4, 1);
        if (hover) {
            int mid = top + (faceBottom - top) / 2;
            for (int i = 0; i < 3; i++) {
                c.fill(TitlePanel.GLINT, 3 + i, mid - 2 + i, 1, 5 - 2 * i);
                c.fill(TitlePanel.GLINT, w - 4 - i, mid - 2 + i, 1, 5 - 2 * i);
            }
        }
        int labelY = top + 1 + (faceBottom - top - 1 - label.getHeight()) / 2 + 1;
        PixelFont.draw(g, label, x + (w - label.getWidth()) / 2 * scale, y + labelY * scale, scale);
    }

    /** Fills whole font cells relative to the plaque's top-left corner. */
    private record Cells(Graphics2D g, int scale, int x, int y) {
        void fill(Color color, int col, int row, int cols, int rows) {
            if (cols <= 0 || rows <= 0) return;
            g.setColor(color);
            g.fillRect(x + col * scale, y + row * scale, cols * scale, rows * scale);
        }
    }
}
