/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Displays the developer list over the title painting.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/** A translucent team card that intercepts mouse input across the title screen. */
final class CreditsOverlay extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final String[] AUTHORS = {"Liu Zhenhua", "Xie Jiachen", "Keung Chi Ho", "Zhang Yau Hoi", "Sze Chun Yik"};
    private static final Color VEIL = new Color(20, 10, 24, 150);
    private static final Color FACE = new Color(84, 44, 74, 232);
    private static final int CELL = 3;
    private static final int PAD_X = 30;
    private static final int PAD_Y = 20;
    private static final int SECTION_GAP = 14;
    private static final int NAME_GAP = 8;
    private static final int HEADING_SCALE = 4;
    private static final int NAME_SCALE = 3;
    private static final int HINT_SCALE = 2;
    private static final BufferedImage HEADING = PixelFont.render("Author", TitlePanel.LOGO_STYLE);
    private static final BufferedImage HINT = PixelFont.render("Click outside to close", TitlePanel.CREAM_STYLE);
    private final BufferedImage[] names = new BufferedImage[AUTHORS.length];
    private final int cardWidth;
    private final int cardHeight;

    CreditsOverlay() {
        int width = Math.max(HEADING.getWidth() * HEADING_SCALE, HINT.getWidth() * HINT_SCALE);
        int height = HEADING.getHeight() * HEADING_SCALE + HINT.getHeight() * HINT_SCALE + 2 * SECTION_GAP;
        for (int i = 0; i < AUTHORS.length; i++) {
            names[i] = PixelFont.render(AUTHORS[i], TitlePanel.CREAM_STYLE);
            width = Math.max(width, names[i].getWidth() * NAME_SCALE);
            height += names[i].getHeight() * NAME_SCALE;
        }
        cardWidth = width + 2 * PAD_X;
        cardHeight = height + (names.length - 1) * NAME_GAP + 2 * PAD_Y;
        setOpaque(false);
        setVisible(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!cardBounds().contains(event.getPoint())) setVisible(false);
            }
        });
    }

    /** Uses the same centred rectangle for painting and hit testing. */
    private Rectangle cardBounds() {
        return new Rectangle((getWidth() - cardWidth) / 2, (getHeight() - cardHeight) / 2, cardWidth, cardHeight);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;
        g.setColor(VEIL);
        g.fillRect(0, 0, getWidth(), getHeight());
        Rectangle card = cardBounds();
        int y = card.y + PAD_Y;
        paintFrame(g, card);
        drawLine(g, HEADING, y, HEADING_SCALE);
        y += HEADING.getHeight() * HEADING_SCALE + SECTION_GAP;
        for (BufferedImage name : names) {
            drawLine(g, name, y, NAME_SCALE);
            y += name.getHeight() * NAME_SCALE + NAME_GAP;
        }
        drawLine(g, HINT, y - NAME_GAP + SECTION_GAP, HINT_SCALE);
    }

    /** Paints each border as four strips so the title painting shows through the face. */
    private void paintFrame(Graphics2D g, Rectangle card) {
        for (Color color : new Color[] {TitlePanel.INK, TitlePanel.TRIM}) {
            g.setColor(color);
            g.fillRect(card.x, card.y, card.width, CELL);
            g.fillRect(card.x, card.y + card.height - CELL, card.width, CELL);
            g.fillRect(card.x, card.y, CELL, card.height);
            g.fillRect(card.x + card.width - CELL, card.y, CELL, card.height);
            card.grow(-CELL, -CELL);
        }
        g.setColor(FACE);
        g.fillRect(card.x, card.y, card.width, card.height);
    }

    private void drawLine(Graphics2D g, BufferedImage line, int y, int scale) {
        PixelFont.draw(g, line, (getWidth() - line.getWidth() * scale) / 2, y, scale);
    }
}
