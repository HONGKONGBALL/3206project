/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws expanding shell explosions and fading enemy silhouettes.
 */
package towerdefense.entity.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** A sprite that grows and fades in place. */
public final class SpriteEffect extends VisualEffect {
    private final Sprite sprite;
    private final double angle;
    private final double startScale;
    private final double endScale;
    private final Color tint;
    private final boolean mirrored;

    private SpriteEffect(double x, double y, Sprite sprite, double angle, double startScale,
                         double endScale, double duration, Color tint, boolean mirrored) {
        super(x, y, duration);
        this.sprite = sprite;
        this.angle = angle;
        this.startScale = startScale;
        this.endScale = endScale;
        this.tint = tint;
        this.mirrored = mirrored;
    }

    /** Creates a growing shell explosion. */
    public static SpriteEffect explosion(double x, double y) {
        return new SpriteEffect(x, y, Sprite.EXPLOSION, 0, GameConfig.EXPLOSION_START_SCALE,
                GameConfig.EXPLOSION_END_SCALE, GameConfig.EXPLOSION_TIME, null, false);
    }

    /** Expands the two-tile frost ring to the tower's attack radius. */
    public static SpriteEffect frost(double x, double y, double range) {
        return new SpriteEffect(x, y, Sprite.FROST_RING, 0, 0, range, GameConfig.FROST_BURST_TIME, null, false);
    }

    /** Leaves a white silhouette at the enemy's last position and facing. */
    public static SpriteEffect death(double x, double y, Sprite sprite, double heading, boolean mirrored) {
        return new SpriteEffect(x, y, sprite, heading, 1, GameConfig.DEATH_IMAGE_END_SCALE,
                GameConfig.DEATH_IMAGE_TIME, Color.WHITE, mirrored);
    }

    /** Draws the expanding image at its current opacity. */
    @Override
    public void render(Graphics2D graphics) {
        double fraction = progress();
        double scale = startScale + (endScale - startScale) * fraction;
        if (tint != null) {
            sprite.drawTinted(graphics, getX(), getY(), angle, scale, tint, 1 - fraction, mirrored);
        } else {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - fraction)));
            sprite.draw(g, getX(), getY(), angle, scale);
            g.dispose();
        }
    }
}
