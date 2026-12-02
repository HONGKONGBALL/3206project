/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws rising text for rewards, lost lives and wave starts.
 */
package towerdefense.entity.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import towerdefense.core.GameConfig;

/** A centred caption that rises and fades in simulation time. */
public final class FloatingText extends VisualEffect {
    private static final Color GOLD = new Color(255, 213, 74);
    private static final Color LOSS = new Color(255, 96, 88);
    private static final Color BANNER = Color.WHITE;
    private static final Color SHADOW = new Color(41, 32, 29);
    private static final float AMOUNT_SIZE = 16f;
    private static final float BANNER_SIZE = 30f;
    private final String text;
    private final Color color;
    private final float fontSize;
    private final double rise;

    private FloatingText(double x, double y, String text, Color color, float fontSize,
                         double rise, double duration) {
        super(x, y, duration);
        this.text = text;
        this.color = color;
        this.fontSize = fontSize;
        this.rise = rise;
    }

    /** Shows the hit points lost with a repeating sideways offset. */
    public static FloatingText damage(double x, double y, int amount, int variant) {
        boolean large = amount >= GameConfig.LARGE_HIT;
        return new FloatingText(x + GameConfig.damageTextOffset(variant), y, Integer.toString(amount),
                large ? Color.ORANGE : Color.WHITE, large ? GameConfig.LARGE_DAMAGE_FONT : GameConfig.DAMAGE_FONT,
                GameConfig.DAMAGE_TEXT_RISE, GameConfig.DAMAGE_TEXT_TIME);
    }

    /** Shows the gold earned from a kill. */
    public static FloatingText gold(double x, double y, int amount) {
        return new FloatingText(x, y, "+" + amount, GOLD, AMOUNT_SIZE,
                GameConfig.FLOAT_TEXT_RISE, GameConfig.FLOAT_TEXT_TIME);
    }

    /** Shows the life cost of an escape. */
    public static FloatingText livesLost(double x, double y, int amount) {
        return new FloatingText(x, y, "-" + amount, LOSS, AMOUNT_SIZE,
                GameConfig.FLOAT_TEXT_RISE, GameConfig.FLOAT_TEXT_TIME);
    }

    /** Creates a large caption for the start of a wave. */
    public static FloatingText banner(double x, double y, String text) {
        return new FloatingText(x, y, text, BANNER, BANNER_SIZE, GameConfig.BANNER_RISE, GameConfig.BANNER_TIME);
    }

    /** Draws the shadow and foreground with the same fading opacity. */
    @Override
    public void render(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setFont(g.getFont().deriveFont(Font.BOLD, fontSize));
        double fraction = progress();
        int x = (int) Math.round(getX() * GameConfig.TILE_SIZE - g.getFontMetrics().stringWidth(text) / 2.0);
        int y = (int) Math.round((getY() - rise * fraction) * GameConfig.TILE_SIZE);
        int offset = GameConfig.TEXT_SHADOW_OFFSET_PX;
        g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - fraction)));
        g.setColor(SHADOW);
        g.drawString(text, x + offset, y + offset);
        g.setColor(color);
        g.drawString(text, x, y);
        g.dispose();
    }
}
