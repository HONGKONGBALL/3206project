/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Paints the title screen and handles the campaign and climb controls.
 */
package towerdefense.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Displays the title painting and the controls for starting the game. */
final class TitlePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final PixelButton play = new PixelButton("Play");
    private final PixelButton climb = new PixelButton("Tower Climb");

    TitlePanel(Runnable startGame, Runnable startClimb) {
        setLayout(null);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE + GameConfig.SIDE_PANEL_WIDTH,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        play.addActionListener(event -> startGame.run());
        add(play);
        climb.addActionListener(event -> startClimb.run());
        add(climb);
        registerKeyboardAction(event -> startGame.run(), KeyStroke.getKeyStroke("released ENTER"), WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(event -> startGame.run(), KeyStroke.getKeyStroke("released SPACE"), WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(event -> startClimb.run(), KeyStroke.getKeyStroke("C"), WHEN_IN_FOCUSED_WINDOW);
    }

    /** Centres the two game modes below the title. */
    @Override
    public void doLayout() {
        play.setBounds((getWidth() - GameConfig.TITLE_BUTTON_WIDTH) / 2,
                (int) (getHeight() * GameConfig.TITLE_PLAY_TOP_FRACTION),
                GameConfig.TITLE_BUTTON_WIDTH, GameConfig.TITLE_BUTTON_HEIGHT);
        climb.setBounds(play.getX(), play.getY() + play.getHeight() + GameConfig.TITLE_BUTTON_GAP,
                play.getWidth(), play.getHeight());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Sprite.TITLE.drawInto(g, 0, 0, getWidth(), getHeight());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.TITLE_FONT_SIZE));
        drawCentered(g, "TOWER DEFENSE", GameConfig.TITLE_BASELINE_FRACTION, GameConfig.TITLE_SHADOW_PX);
        g.setFont(HudStyle.labelFont());
        drawCentered(g, "Enter or Space to play   ·   C for Tower Climb   ·   B toggles music",
                GameConfig.TITLE_HINT_BASELINE_FRACTION, GameConfig.TEXT_SHADOW_OFFSET_PX);
    }

    private void drawCentered(Graphics g, String text, double baselineFraction, int shadow) {
        int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
        int y = (int) (getHeight() * baselineFraction);
        g.setColor(HudStyle.outline());
        g.drawString(text, x + shadow, y + shadow);
        g.setColor(HudStyle.light());
        g.drawString(text, x, y);
    }
}
