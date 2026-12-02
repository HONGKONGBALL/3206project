/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Draws evenly spaced particles spreading from an impact.
 */
package towerdefense.entity.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.core.GameConfig;

/** A short spray of squares with alternating colours. */
public final class Particles extends VisualEffect {
    private static final Color SPARK = new Color(255, 241, 170);
    private static final Color ICE = new Color(170, 226, 255);
    private final Color first;
    private final Color second;
    private final int count;
    private final double phase;

    private Particles(double x, double y, int variant, int count, Color first, Color second) {
        super(x, y, GameConfig.PARTICLE_TIME);
        this.count = count;
        this.first = first;
        this.second = second;
        phase = variant * GameConfig.PARTICLE_PHASE_STEP;
    }

    /** Creates pale yellow arrow sparks. */
    public static Particles hit(double x, double y, int variant) {
        return new Particles(x, y, variant, GameConfig.HIT_PARTICLES, SPARK, SPARK);
    }

    /** Creates white and grey particles when an enemy dies. */
    public static Particles death(double x, double y, int variant) {
        return new Particles(x, y, variant, GameConfig.DEATH_PARTICLES, Color.WHITE, Color.LIGHT_GRAY);
    }

    /** Creates orange and dark debris from a shell. */
    public static Particles debris(double x, double y, int variant) {
        return new Particles(x, y, variant, GameConfig.DEBRIS_PARTICLES, Color.ORANGE, Color.DARK_GRAY);
    }

    /** Creates pale blue crystals from an Ice pulse. */
    public static Particles frost(double x, double y, int variant) {
        return new Particles(x, y, variant, GameConfig.FROST_PARTICLES, ICE, ICE);
    }

    /** Draws squares that slow down as they travel outwards. */
    @Override
    public void render(Graphics2D graphics) {
        double remaining = 1 - progress();
        double radius = GameConfig.PARTICLE_REACH * (1 - remaining * remaining);
        int size = GameConfig.PARTICLE_SIZE_PX;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) remaining));
        for (int i = 0; i < count; i++) {
            double angle = phase + 2 * Math.PI * i / count;
            int x = (int) Math.round((getX() + radius * Math.cos(angle)) * GameConfig.TILE_SIZE);
            int y = (int) Math.round((getY() + radius * Math.sin(angle)) * GameConfig.TILE_SIZE);
            g.setColor(i % 2 == 0 ? first : second);
            g.fillRect(x - size / 2, y - size / 2, size, size);
        }
        g.dispose();
    }
}
