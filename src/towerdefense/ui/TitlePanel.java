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
    static final Color GLINT = new Color(255, 251, 232);
    static final Color TRIM = new Color(214, 158, 72);
    static final PixelFont.Style LOGO_STYLE = new PixelFont.Style(GOLD, GLINT, INK, new Color(43, 22, 49, 150), true);
    /** Gold lettering for plaque buttons. */
    static final PixelFont.Style PLAQUE_STYLE = new PixelFont.Style(GOLD, GLINT, INK, new Color(30, 12, 30), true);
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

    /** A pixel-art plaque button, painted by {@link PixelPlaque}. */
    private static final class PlaqueButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final BufferedImage label;
        private final int scale;

        PlaqueButton(String text, int scale) {
            super(text);
            this.scale = scale;
            label = PixelFont.render(text, PLAQUE_STYLE);
            setFocusable(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            return PixelPlaque.size(label, scale);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            boolean pressed = getModel().isPressed() && getModel().isArmed();
            PixelPlaque.paint((Graphics2D) graphics, label, scale, 0, 0, getWidth(), getHeight(),
                    getModel().isRollover(), pressed);
        }
    }
}
