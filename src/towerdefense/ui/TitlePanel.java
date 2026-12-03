/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Paints the title screen and handles the start controls.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Displays the title painting, the pixel-art logo and the button that starts a run. */
final class TitlePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    static final Color INK = new Color(43, 22, 49);
    private static final Color[] GOLD = {
        new Color(255, 240, 190), new Color(255, 224, 138), new Color(255, 206, 96), new Color(247, 180, 62),
        new Color(238, 154, 48), new Color(224, 129, 42), new Color(201, 104, 42),
    };
    private static final Color GLINT = new Color(255, 251, 232);
    static final Color TRIM = new Color(214, 158, 72);
    static final PixelFont.Style LOGO_STYLE = new PixelFont.Style(GOLD, GLINT, INK, new Color(43, 22, 49, 150), true);
    static final PixelFont.Style CREAM_STYLE = new PixelFont.Style(new Color[] {new Color(250, 242, 222)},
            null, INK, new Color(43, 22, 49, 120), false);
    private static final BufferedImage LOGO = PixelFont.render("EE3206: SOTA", LOGO_STYLE);
    private static final BufferedImage HINT = PixelFont.render("Press Enter to start   \u00b7   B for music", CREAM_STYLE);
    private final PlaqueButton start = new PlaqueButton("Start Game", GameConfig.TITLE_START_SCALE);
    private final PlaqueButton developers = new PlaqueButton("Developers", GameConfig.TITLE_CREDITS_BUTTON_SCALE);
    private final CreditsOverlay credits = new CreditsOverlay();

    TitlePanel(Runnable startClimb) {
        setLayout(null);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE + GameConfig.SIDE_PANEL_WIDTH,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        ActionListener begin = event -> {
            if (!credits.isVisible()) startClimb.run();
        };
        start.addActionListener(begin);
        developers.addActionListener(event -> showCredits());
        add(start);
        add(developers);
        add(credits, 0);
        registerKeyboardAction(begin, KeyStroke.getKeyStroke("released ENTER"), WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(begin, KeyStroke.getKeyStroke("C"), WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(event -> credits.setVisible(false), KeyStroke.getKeyStroke("ESCAPE"), WHEN_IN_FOCUSED_WINDOW);
    }

    /** Clears hover highlights before revealing the team card. */
    private void showCredits() {
        start.getModel().setRollover(false);
        developers.getModel().setRollover(false);
        credits.setVisible(true);
        repaint();
    }

    /** The transparent overlay shares its painting area with both buttons. */
    @Override
    public boolean isOptimizedDrawingEnabled() { return false; }

    /** Centres the two plaques below the logo and fits the overlay to the panel. */
    @Override
    public void doLayout() {
        centerButton(start, (int) (getHeight() * GameConfig.TITLE_BUTTON_TOP_FRACTION));
        centerButton(developers, start.getY() + start.getHeight() + GameConfig.TITLE_BUTTON_GAP_PX);
        credits.setBounds(0, 0, getWidth(), getHeight());
    }

    private void centerButton(PlaqueButton button, int y) {
        Dimension size = button.getPreferredSize();
        button.setBounds((getWidth() - size.width) / 2, y, size.width, size.height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Sprite.TITLE.drawInto(g, 0, 0, getWidth(), getHeight());
        drawCentered(g, LOGO, GameConfig.TITLE_LOGO_SCALE, GameConfig.TITLE_LOGO_TOP_FRACTION);
        drawCentered(g, HINT, GameConfig.TITLE_HINT_SCALE, GameConfig.TITLE_HINT_TOP_FRACTION);
    }

    private void drawCentered(Graphics2D g, BufferedImage image, int scale, double topFraction) {
        int x = (getWidth() - image.getWidth() * scale) / 2;
        PixelFont.draw(g, image, x, (int) (getHeight() * topFraction), scale);
    }

    /** A pixel-art plaque: dark rim, gold trim, plum face with a lit top row and a shaded base. */
    private static final class PlaqueButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final int PAD_X = 7;
        private static final int PAD_Y = 3;
        private static final int BASE = 2;
        private static final Color FACE = new Color(84, 44, 74);
        private static final Color FACE_HOVER = new Color(110, 60, 94);
        private static final Color LIT = new Color(132, 82, 114);
        private static final Color LIT_HOVER = new Color(160, 106, 140);
        private static final Color SHADE = new Color(52, 24, 48);
        private final BufferedImage label;
        private final int scale;

        PlaqueButton(String text, int scale) {
            super(text);
            this.scale = scale;
            label = PixelFont.render(text, new PixelFont.Style(GOLD, GLINT, INK, new Color(30, 12, 30), true));
            setFocusable(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension((label.getWidth() + 2 * PAD_X) * scale,
                    (label.getHeight() + 2 * PAD_Y + BASE) * scale);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics;
            int s = scale;
            int w = getWidth() / s;
            int h = getHeight() / s;
            boolean pressed = getModel().isPressed() && getModel().isArmed();
            boolean hover = getModel().isRollover();
            int top = pressed ? BASE : 0;
            int faceBottom = h - BASE;
            cells(g, s, INK, 1, top, w - 2, h - top);
            cells(g, s, INK, 0, top + 1, w, h - top - 2);
            cells(g, s, TRIM, 1, top + 1, w - 2, h - top - 2);
            if (!pressed) cells(g, s, SHADE, 2, faceBottom - 1, w - 4, BASE);
            cells(g, s, hover ? FACE_HOVER : FACE, 2, top + 2, w - 4, faceBottom - top - 3);
            cells(g, s, hover ? LIT_HOVER : LIT, 2, top + 2, w - 4, 1);
            if (hover) {
                int mid = top + (faceBottom - top) / 2;
                for (int i = 0; i < 3; i++) {
                    cells(g, s, GLINT, 3 + i, mid - 2 + i, 1, 5 - 2 * i);
                    cells(g, s, GLINT, w - 4 - i, mid - 2 + i, 1, 5 - 2 * i);
                }
            }
            int labelY = top + 1 + (faceBottom - top - 1 - label.getHeight()) / 2 + 1;
            PixelFont.draw(g, label, (w - label.getWidth()) / 2 * s, labelY * s, s);
        }

        private static void cells(Graphics2D g, int s, Color color, int x, int y, int w, int h) {
            if (w <= 0 || h <= 0) return;
            g.setColor(color);
            g.fillRect(x * s, y * s, w * s, h * s);
        }
    }
}
