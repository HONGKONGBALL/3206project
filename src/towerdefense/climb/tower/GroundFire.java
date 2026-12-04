/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws a napalm patch as flickering pixel flames over glowing embers and a soft scorch mark.
 */
package towerdefense.climb.tower;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.fx.VisualEffect;

/** Burning ground: scattered looping flames that light up one by one and die out one by one. */
public final class GroundFire extends VisualEffect {
    private static final double PIXEL_SCALE = (double) GameConfig.SPRITE_PIXELS_PER_TILE / GameConfig.TILE_SIZE;
    private static final double FRAMES_PER_SECOND = 10;
    private static final int BIG_FLAMES = 3;
    private static final double SMALL_FLAMES_PER_TILE_AREA = 1.6;
    private static final double CORE_SPREAD = 0.3;
    private static final double FLAME_SPREAD = 0.72;
    private static final double LIGHT_STAGGER = 0.25;
    private static final double SMALL_LIGHT_DELAY = 0.08;
    private static final double LIGHT_TIME = 0.16;
    private static final double BED_SPREAD = 0.55;
    private static final double OUT_STAGGER = 0.6;
    private static final double OUT_TIME = 0.4;
    private static final double SCORCH_IN_TIME = 0.3;
    private static final double SCORCH_OUT_TIME = 0.8;
    private static final double SCORCH_SPREAD = 0.85;
    private static final int EMBERS = 18;
    private static final Color EMBER_HOT = new Color(255, 196, 84);
    private static final Color EMBER_DIM = new Color(196, 74, 30);
    private static final int CORE = 0x2a1d16;
    private static final int RIM = 0x4a3529;
    private static final int BED_HOT = 0xd8642a;
    private static final int BED_DIM = 0x9c3a1e;

    private final double duration;
    private final BufferedImage scorch;
    private final BufferedImage bed;
    private final List<double[]> flames = new ArrayList<>();
    private final int[][] embers = new int[EMBERS][];

    /** Creates a burning ground effect at the supplied tile centre. */
    public GroundFire(double x, double y, double radius, double duration) {
        super(x, y, duration);
        this.duration = duration;
        Random random = new Random(Double.doubleToLongBits(x) * 31 + Double.doubleToLongBits(y));
        scorch = paintBlot(random, (int) Math.round(radius * SCORCH_SPREAD * GameConfig.TILE_SIZE),
                new int[] {0x70 << 24 | CORE, 0x50 << 24 | CORE, 0x30 << 24 | RIM});
        bed = paintBlot(random, (int) Math.round(radius * BED_SPREAD * GameConfig.TILE_SIZE),
                new int[] {0x88 << 24 | BED_HOT, 0x60 << 24 | BED_DIM, 0x34 << 24 | BED_DIM});
        placeFlames(random, radius);
        int reach = (int) Math.round(radius * FLAME_SPREAD * GameConfig.TILE_SIZE);
        for (int i = 0; i < EMBERS; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = Math.sqrt(random.nextDouble()) * reach;
            embers[i] = new int[] {(int) Math.round(distance * Math.cos(angle)),
                    (int) Math.round(distance * Math.sin(angle)), random.nextInt(1000)};
        }
    }

    /** Puts a few tall flames near the centre and a loose ring of small ones, nearest-to-viewer drawn last. */
    private void placeFlames(Random random, double radius) {
        int small = Math.max(3, (int) Math.round(SMALL_FLAMES_PER_TILE_AREA * Math.PI * radius * radius));
        ring(random, BIG_FLAMES, radius * 0.08, radius * CORE_SPREAD, false);
        ring(random, small, radius * 0.45, radius * FLAME_SPREAD, true);
        flames.sort((a, b) -> Double.compare(a[1], b[1]));
    }

    /** Spaces flames round the centre with jittered angles and distances so no two line up. */
    private void ring(Random random, int count, double inner, double outer, boolean small) {
        double offset = random.nextDouble() * 2 * Math.PI;
        for (int i = 0; i < count; i++) {
            double angle = offset + 2 * Math.PI * (i + random.nextDouble() * 0.5) / count;
            double distance = inner + random.nextDouble() * (outer - inner);
            double light = random.nextDouble() * LIGHT_STAGGER + (small ? SMALL_LIGHT_DELAY : 0);
            flames.add(new double[] {distance * Math.cos(angle), distance * Math.sin(angle), random.nextDouble(),
                    light, random.nextDouble() * OUT_STAGGER, small ? 1 : 0});
        }
    }

    /** Paints a ragged blot whose three tones go from its middle to its broken edge. */
    private static BufferedImage paintBlot(Random random, int r, int[] tones) {
        int size = 2 * r + 1;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        int lobes = 8;
        double[] wobble = new double[lobes];
        for (int i = 0; i < lobes; i++) wobble[i] = 0.75 + random.nextDouble() * 0.25;
        for (int py = 0; py < size; py++) {
            for (int px = 0; px < size; px++) {
                double dx = px - r;
                double dy = py - r;
                double turn = (Math.atan2(dy, dx) + 2 * Math.PI) / (2 * Math.PI) * lobes;
                int lobe = (int) turn % lobes;
                double t = turn - Math.floor(turn);
                double edge = r * (wobble[lobe] * (1 - t) + wobble[(lobe + 1) % lobes] * t);
                double d = Math.hypot(dx, dy) / edge + random.nextDouble() * 0.1;
                int argb;
                if (d < 0.5) argb = tones[0];
                else if (d < 0.8) argb = tones[1];
                else if (d < 1.0) argb = tones[2];
                else continue;
                image.setRGB(px, py, argb);
            }
        }
        return image;
    }

    /** Ends the drawing with its ground patch when the wave is cleared. */
    @Override
    public void waveCleared() {
        markDead();
    }

    @Override
    public void render(Graphics2D graphics) {
        double age = progress() * duration;
        double left = duration - age;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double tile = GameConfig.TILE_SIZE;
        int cx = (int) Math.round(getX() * tile);
        int cy = (int) Math.round(getY() * tile);
        double scorchAlpha = Math.min(1, Math.min(age / SCORCH_IN_TIME, left / SCORCH_OUT_TIME));
        g.setComposite(AlphaComposite.SrcOver.derive((float) clamp(scorchAlpha)));
        g.drawImage(scorch, cx - scorch.getWidth() / 2, cy - scorch.getHeight() / 2, null);
        double bedAlpha = Math.min(age / LIGHT_STAGGER, left / OUT_STAGGER) * (0.85 + 0.15 * Math.sin(age * 9));
        g.setComposite(AlphaComposite.SrcOver.derive((float) clamp(bedAlpha)));
        g.drawImage(bed, cx - bed.getWidth() / 2, cy - bed.getHeight() / 2, null);
        g.setComposite(AlphaComposite.SrcOver.derive((float) clamp(scorchAlpha)));
        int tick = (int) (age * FRAMES_PER_SECOND);
        for (int[] ember : embers) {
            int glow = (tick + ember[2]) % 7;
            if (glow > 3) continue;
            g.setColor(glow == 0 ? EMBER_HOT : EMBER_DIM);
            g.fillRect(cx + ember[0], cy + ember[1], 1, 1);
        }
        g.setComposite(AlphaComposite.SrcOver);
        Sprite sprite = Sprite.FIRE_PATCH;
        int frames = sprite.frameCount() / 2;
        for (double[] flame : flames) {
            // Flames grow from small to tall when lit and shrink back before going out, always opaque.
            double life = Math.min((age - flame[3]) / LIGHT_TIME, (left - flame[4]) / OUT_TIME);
            boolean small = flame[5] > 0;
            if (life <= 0 || small && life < 0.5) continue;
            int variant = small || life < 0.5 ? 1 : 0;
            int frame = (int) (age * FRAMES_PER_SECOND + flame[2] * frames) % frames + variant * frames;
            double fx = (cx + Math.round(flame[0] * tile)) / tile;
            double fy = (cy + Math.round(flame[1] * tile)) / tile;
            sprite.draw(g, fx, fy, 0, PIXEL_SCALE, false, frame);
        }
        g.dispose();
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
