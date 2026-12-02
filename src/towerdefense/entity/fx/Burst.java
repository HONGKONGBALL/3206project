/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws an expanding, fading ring at a map event.
 */
package towerdefense.entity.fx;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import towerdefense.core.GameConfig;

/** A ring that expands and thins over its lifetime. */
public final class Burst extends VisualEffect {
    private static final Color SPARK = new Color(255, 240, 158);
    private static final Color PUFF = Color.WHITE;
    private static final Color DUST = new Color(218, 181, 135);
    private static final Color BASE_HIT = new Color(255, 74, 64);
    private static final Color BLAST = new Color(255, 151, 49);
    private static final Color FROST = new Color(167, 225, 255);
    private final Color color;
    private final double startRadius;
    private final double endRadius;

    /** Creates a ring with radii in tiles and a duration in seconds. */
    public Burst(double x, double y, Color color, double startRadius, double endRadius, double duration) {
        super(x, y, duration);
        this.color = color;
        this.startRadius = startRadius;
        this.endRadius = endRadius;
    }

    /** Creates a shell impact ring that reaches the damage radius. */
    public static Burst blast(double x, double y, double radius) {
        return new Burst(x, y, BLAST, 0, radius, GameConfig.BLAST_BURST_TIME);
    }

    /** Creates an Ice pulse that reaches the tower's range. */
    public static Burst frost(double x, double y, double radius) {
        return new Burst(x, y, FROST, 0, radius, GameConfig.FROST_BURST_TIME);
    }

    /** Creates a short flash at the tip of an Arrow tower's barrel. */
    public static Burst muzzle(double x, double y) {
        return new Burst(x, y, SPARK, 0, GameConfig.MUZZLE_RADIUS, GameConfig.MUZZLE_TIME);
    }

    /** Creates a hit spark. */
    public static Burst hit(double x, double y) {
        return new Burst(x, y, SPARK, GameConfig.HIT_START_RADIUS,
                GameConfig.HIT_END_RADIUS, GameConfig.HIT_BURST_TIME);
    }

    /** Creates a death puff. */
    public static Burst death(double x, double y) {
        return new Burst(x, y, PUFF, GameConfig.DEATH_START_RADIUS,
                GameConfig.DEATH_END_RADIUS, GameConfig.DEATH_BURST_TIME);
    }

    /** Creates a placement dust ring. */
    public static Burst dust(double x, double y) {
        return new Burst(x, y, DUST, GameConfig.DUST_START_RADIUS,
                GameConfig.DUST_END_RADIUS, GameConfig.DUST_BURST_TIME);
    }

    /** Creates a base impact ring. */
    public static Burst baseHit(double x, double y) {
        return new Burst(x, y, BASE_HIT, GameConfig.BASE_START_RADIUS,
                GameConfig.BASE_END_RADIUS, GameConfig.BASE_BURST_TIME);
    }

    /** Draws the ring at its current radius and opacity. */
    @Override
    public void render(Graphics2D graphics) {
        double fraction = progress();
        double radius = (startRadius + (endRadius - startRadius) * fraction) * GameConfig.TILE_SIZE;
        float width = (float) (GameConfig.RING_START_WIDTH_PX
                + fraction * (GameConfig.RING_END_WIDTH_PX - GameConfig.RING_START_WIDTH_PX));
        Graphics2D g = (Graphics2D) graphics.create();
        g.setColor(color);
        g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - fraction)));
        g.setStroke(new BasicStroke(width));
        g.draw(new Ellipse2D.Double(getX() * GameConfig.TILE_SIZE - radius,
                getY() * GameConfig.TILE_SIZE - radius, 2 * radius, 2 * radius));
        g.dispose();
    }
}
