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
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Displays the title painting, the pixel-art logo and the button that starts a run. */
final class TitlePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(43, 22, 49);
    private static final Color[] GOLD = {
        new Color(255, 240, 190), new Color(255, 224, 138), new Color(255, 206, 96), new Color(247, 180, 62),
        new Color(238, 154, 48), new Color(224, 129, 42), new Color(201, 104, 42),
    };
    private static final Color GLINT = new Color(255, 251, 232);
    private static final BufferedImage LOGO = PixelFont.render("EE3206: SOTA",
            new PixelFont.Style(GOLD, GLINT, INK, new Color(43, 22, 49, 150), true));
    private static final BufferedImage HINT = PixelFont.render("Press Enter to start   \u00b7   B for music",
            new PixelFont.Style(new Color[] {new Color(250, 242, 222)}, null, INK, new Color(43, 22, 49, 120), false));
    private static final Color CREAM = new Color(250, 242, 222);
    private static final String[] AUTHORS = {"A", "B", "C", "D", "E"};
    private static final BufferedImage AUTHOR_LABEL = PixelFont.render("Author:",
            new PixelFont.Style(GOLD, GLINT, INK, new Color(43, 22, 49, 120), false));
    private static final BufferedImage[] AUTHOR_NAMES = new BufferedImage[AUTHORS.length];
    /** Font cells between the tops of two credit lines and between the label and the names. */
    private static final int CREDIT_PITCH = 11;
    private static final int CREDIT_GAP = 3;
    private static final int CREDIT_SCALE = 2;
    private static final int CREDIT_MARGIN_PX = 26;

    static {
        for (int i = 0; i < AUTHORS.length; i++) {
            AUTHOR_NAMES[i] = PixelFont.render(AUTHORS[i], new PixelFont.Style(new Color[] {CREAM}, null, INK, new Color(43, 22, 49, 120), false));
        }
    }

    private final StartButton start = new StartButton();

    TitlePanel(Runnable startClimb) {
        setLayout(null);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE + GameConfig.SIDE_PANEL_WIDTH,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        start.addActionListener(event -> startClimb.run());
        add(start);
        registerKeyboardAction(event -> startClimb.run(), KeyStroke.getKeyStroke("released ENTER"), WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(event -> startClimb.run(), KeyStroke.getKeyStroke("C"), WHEN_IN_FOCUSED_WINDOW);
    }

    /** Centres the start button below the logo. */
    @Override
    public void doLayout() {
        Dimension size = start.getPreferredSize();
        start.setBounds((getWidth() - size.width) / 2, (int) (getHeight() * GameConfig.TITLE_BUTTON_TOP_FRACTION),
                size.width, size.height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Sprite.TITLE.drawInto(g, 0, 0, getWidth(), getHeight());
        drawCentered(g, LOGO, GameConfig.TITLE_LOGO_SCALE, GameConfig.TITLE_LOGO_TOP_FRACTION);
        drawCentered(g, HINT, GameConfig.TITLE_HINT_SCALE, GameConfig.TITLE_HINT_TOP_FRACTION);
        drawCredits(g);
    }

    /** Draws the developer list in the lower right corner: "Author:" and one name per line. */
    private void drawCredits(Graphics2D g) {
        int nameWidth = 0;
        for (BufferedImage name : AUTHOR_NAMES) nameWidth = Math.max(nameWidth, name.getWidth());
        int s = CREDIT_SCALE;
        int width = (AUTHOR_LABEL.getWidth() + CREDIT_GAP + nameWidth) * s;
        int height = ((AUTHOR_NAMES.length - 1) * CREDIT_PITCH + AUTHOR_LABEL.getHeight()) * s;
        int x = getWidth() - CREDIT_MARGIN_PX - width;
        int y = getHeight() - CREDIT_MARGIN_PX - height;
        PixelFont.draw(g, AUTHOR_LABEL, x, y, s);
        int nameX = x + (AUTHOR_LABEL.getWidth() + CREDIT_GAP) * s;
        for (int i = 0; i < AUTHOR_NAMES.length; i++) {
            PixelFont.draw(g, AUTHOR_NAMES[i], nameX, y + i * CREDIT_PITCH * s, s);
        }
    }

    private void drawCentered(Graphics2D g, BufferedImage image, int scale, double topFraction) {
        int x = (getWidth() - image.getWidth() * scale) / 2;
        PixelFont.draw(g, image, x, (int) (getHeight() * topFraction), scale);
    }

    /** A pixel-art plaque: dark rim, gold trim, plum face with a lit top row and a shaded base. */
    private static final class StartButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final int PAD_X = 7;
        private static final int PAD_Y = 3;
        private static final int BASE = 2;
        private static final Color TRIM = new Color(214, 158, 72);
        private static final Color FACE = new Color(84, 44, 74);
        private static final Color FACE_HOVER = new Color(110, 60, 94);
        private static final Color LIT = new Color(132, 82, 114);
        private static final Color LIT_HOVER = new Color(160, 106, 140);
        private static final Color SHADE = new Color(52, 24, 48);
        private static final BufferedImage LABEL = PixelFont.render("Start Game",
                new PixelFont.Style(GOLD, GLINT, INK, new Color(30, 12, 30), true));

        StartButton() {
            super("Start Game");
            setFocusable(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            int scale = GameConfig.TITLE_START_SCALE;
            return new Dimension((LABEL.getWidth() + 2 * PAD_X) * scale,
                    (LABEL.getHeight() + 2 * PAD_Y + BASE) * scale);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics;
            int s = GameConfig.TITLE_START_SCALE;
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
            int labelY = top + 1 + (faceBottom - top - 1 - LABEL.getHeight()) / 2 + 1;
            PixelFont.draw(g, LABEL, (w - LABEL.getWidth()) / 2 * s, labelY * s, s);
        }

        private static void cells(Graphics2D g, int s, Color color, int x, int y, int w, int h) {
            if (w <= 0 || h <= 0) return;
            g.setColor(color);
            g.fillRect(x * s, y * s, w * s, h * s);
        }
    }
}
