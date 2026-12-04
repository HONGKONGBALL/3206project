/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Plays the summit cut-in where the sealed Warden cleaves the outer gate.
 */
package towerdefense.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.GameMap;

/**
 * Draws the summit's wall-breaking sequence. Near the gate the Warden shatters every tower
 * (a shake and a shock ring while play goes on). At the gate the game loop is held for
 * {@link #HOLD_NANOS}: the Warden raises its axe, the screen cuts to black, a close-up shows the
 * axe cleaving the closed gate, and a white flash opens on the inner citadel. Only the UI is
 * involved; the simulation has already settled the wall and switched the map on that step.
 */
final class WallBreach implements GameListener {
    static final long HOLD_NANOS = 4_700_000_000L;
    private static final double RAISE_END = 1.1;
    private static final double BLACK_FULL = 1.3;
    private static final double CLOSE_START = 1.75;
    private static final double CHOP = 1.95;
    private static final double IMPACT = 2.05;
    private static final double WHITE_START = 3.4;
    private static final double WHITE_FULL = 3.8;
    private static final double ZOOM = 2.2;
    private static final double LIFT = -1.1;
    private static final double SWING = 1.0;
    /** Pivot of the axe in the Warden's 224-pixel source image: the gripping hand. */
    private static final int GRIP_X = 163;
    private static final int GRIP_Y = 100;
    private static final Color AURA = new Color(200, 110, 255);
    private static final Color CRACK = new Color(34, 22, 38);
    private static final Color LIP = new Color(236, 214, 184, 110);
    private static final Color BAR = new Color(214, 132, 44);
    private static final Color[] STONE = {
        new Color(214, 198, 172), new Color(168, 150, 128), new Color(118, 102, 96), new Color(232, 186, 88)
    };

    private final LongSupplier clock;
    private final World world;
    private final List<double[]> wrecks = new ArrayList<>();
    private LongConsumer hold = nanos -> { };
    private long start = -1;
    private long shatterStart = -1;
    private double shatterX;
    private double shatterY;
    private boolean armed;
    private BufferedImage outer;
    private Figure figure;
    private double gateX;
    private double gateY;
    private final List<int[][]> cracks = new ArrayList<>();
    private final List<double[]> debris = new ArrayList<>();

    WallBreach(LongSupplier clock, World world) {
        this.clock = clock;
        this.world = world;
    }

    void holdWith(LongConsumer hold) {
        this.hold = hold;
    }

    /** Starts the shock ring and shake when the Warden shatters the towers; runs on the game thread. */
    @Override
    public void onTowersShattered(Enemy warden) {
        double x = warden.getX() * GameConfig.TILE_SIZE;
        double y = warden.getY() * GameConfig.TILE_SIZE;
        List<double[]> spots = new ArrayList<>();
        Random random = new Random(42);
        for (var tower : world.getTowers()) {
            double tx = tower.getX() * GameConfig.TILE_SIZE, ty = tower.getY() * GameConfig.TILE_SIZE;
            spots.add(new double[] {tx, ty, -1});
            for (int i = 0; i < 12; i++) {
                double angle = random.nextDouble() * Math.PI * 2, speed = 40 + random.nextDouble() * 120;
                spots.add(new double[] {tx, ty, Math.cos(angle) * speed, Math.sin(angle) * speed - 120,
                    3 + random.nextInt(4), random.nextInt(STONE.length)});
            }
        }
        SwingUtilities.invokeLater(() -> {
            shatterX = x;
            shatterY = y;
            wrecks.clear();
            wrecks.addAll(spots);
            shatterStart = clock.getAsLong();
        });
    }

    /** Captures the outer wall and starts the cut-in; runs on the game thread under the World lock. */
    @Override
    public void onWallBroken(Enemy warden) {
        Sprite body = warden.getSprite();
        double x = warden.getX();
        double y = warden.getY();
        BufferedImage snapshot = snapshot(world.getMap());
        hold.accept(HOLD_NANOS);
        SwingUtilities.invokeLater(() -> begin(body, x, y, snapshot));
    }

    private static BufferedImage snapshot(GameMap map) {
        BufferedImage image = new BufferedImage(map.cols() * GameConfig.TILE_SIZE,
                map.rows() * GameConfig.TILE_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        map.render(g);
        g.dispose();
        return image;
    }

    void begin(Sprite body, double x, double y, BufferedImage wall) {
        figure = new Figure(body);
        gateX = x * GameConfig.TILE_SIZE;
        gateY = y * GameConfig.TILE_SIZE;
        start = clock.getAsLong();
        armed = true;
        outer = wall;
        buildShards();
    }

    private void buildShards() {
        Random random = new Random(3206);
        cracks.clear();
        double[] angles = {-170, -150, -195, -10, -30, 15, -95, -125, -60};
        for (double degrees : angles) {
            int steps = 4 + random.nextInt(6);
            int[][] points = new int[steps + 1][2];
            double px = gateX, py = gateY - 14, direction = Math.toRadians(degrees);
            points[0] = new int[] {(int) px, (int) py};
            for (int i = 1; i <= steps; i++) {
                direction += (random.nextDouble() - 0.5) * 0.7;
                double length = 8 + random.nextInt(9);
                px += Math.cos(direction) * length;
                py += Math.sin(direction) * length * 0.55;
                points[i] = new int[] {(int) px, (int) py};
            }
            cracks.add(points);
        }
        debris.clear();
        for (int i = 0; i < 56; i++) {
            double side = random.nextBoolean() ? 1 : -1;
            debris.add(new double[] {
                gateX + (random.nextDouble() - 0.5) * 40, gateY - 10 + (random.nextDouble() - 0.5) * 30,
                side * (20 + random.nextDouble() * 160), -(60 + random.nextDouble() * 200),
                2 + random.nextInt(5), random.nextInt(STONE.length), 1.0 + random.nextDouble() * 0.9
            });
        }
    }

    /** Reports whether the loop is still held for the cut-in. */
    boolean playing() {
        return start >= 0 && seconds(start) < HOLD_NANOS / 1e9;
    }

    /** Keeps the broken gate on the outer wall if the citadel has not opened yet. */
    void drawUnder(Graphics2D g, GameMap map) {
        if (!armed || playing()) return;
        if (!map.traps().isEmpty()) {
            armed = false;
            outer = null;
            return;
        }
        drawBreach(g, 1, 0);
    }

    /** Shakes the battlefield for the tower shatter and the impact. */
    void applyShake(Graphics2D g) {
        double amplitude = 0, t = 0;
        if (shatterStart >= 0) {
            double since = seconds(shatterStart);
            amplitude = Math.max(amplitude, 11 * Math.max(0, 1 - since / 1.1));
            t = since;
        }
        if (start >= 0) {
            double since = seconds(start);
            if (since < RAISE_END) amplitude = Math.max(amplitude, 2.5 * since / RAISE_END);
            else if (since >= IMPACT) amplitude = Math.max(amplitude, 9 * Math.max(0, 1 - (since - IMPACT) / 1.0));
            t = since;
        }
        if (amplitude <= 0.05) return;
        g.translate(Math.round(amplitude * Math.sin(t * 71)), Math.round(amplitude * Math.cos(t * 53)));
    }

    /** Draws the shock ring and the cut-in over the battlefield in map units. */
    void drawOver(Graphics2D graphics, GameMap map, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        drawShockRing(g, width, height);
        if (armed && playing()) {
            double t = seconds(start);
            if (t < BLACK_FULL) drawRaise(g, t, width, height);
            else if (t < CLOSE_START) drawBlack(g, t, width, height);
            else if (t < WHITE_FULL) drawCloseUp(g, t, width, height);
            drawWhite(g, t, width, height);
        }
        g.dispose();
    }

    private void drawShockRing(Graphics2D g, int width, int height) {
        if (shatterStart < 0) return;
        double since = seconds(shatterStart);
        if (since > 1.0) return;
        drawWrecks(g, since);
        if (since > 0.9) return;
        double grow = since / 0.9;
        int r = (int) (40 + grow * Math.hypot(width, height));
        g.setComposite(AlphaComposite.SrcOver.derive((float) (0.22 * (1 - grow))));
        g.setColor(AURA);
        g.fillRect(-20, -20, width + 40, height + 40);
        g.setComposite(AlphaComposite.SrcOver.derive((float) (0.9 * (1 - grow))));
        g.setStroke(new BasicStroke(10));
        g.drawOval((int) shatterX - r, (int) shatterY - r, r * 2, r * 2);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawOval((int) shatterX - r, (int) shatterY - r, r * 2, r * 2);
        g.setStroke(new BasicStroke(1));
        g.setComposite(AlphaComposite.SrcOver);
    }

    /** Purple bolts from the Warden to every tower, then the towers' pieces flying apart. */
    private void drawWrecks(Graphics2D g, double since) {
        Random jag = new Random((long) (since * 30));
        for (double[] w : wrecks) {
            if (w[2] != -1) {
                double px = w[0] + w[2] * since, py = w[1] + w[3] * since + 0.5 * 400 * since * since;
                g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, 1 - since / 0.9)));
                g.setColor(STONE[(int) w[5]]);
                g.fillRect((int) px, (int) py, (int) w[4], (int) w[4]);
                g.setColor(CRACK);
                g.drawRect((int) px, (int) py, (int) w[4], (int) w[4]);
                continue;
            }
            if (since > 0.35) continue;
            g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - since / 0.35)));
            int[] xs = new int[8], ys = new int[8];
            for (int i = 0; i < 8; i++) {
                double f = i / 7.0;
                xs[i] = (int) (shatterX + (w[0] - shatterX) * f + (i % 7 == 0 ? 0 : jag.nextInt(17) - 8));
                ys[i] = (int) (shatterY + (w[1] - shatterY) * f + (i % 7 == 0 ? 0 : jag.nextInt(17) - 8));
            }
            g.setColor(AURA);
            g.setStroke(new BasicStroke(5));
            g.drawPolyline(xs, ys, 8);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawPolyline(xs, ys, 8);
            g.setStroke(new BasicStroke(1));
            int r = (int) (10 + 50 * since);
            g.setColor(AURA);
            g.drawOval((int) w[0] - r, (int) w[1] - r, r * 2, r * 2);
        }
        g.setComposite(AlphaComposite.SrcOver);
    }

    /** The Warden stands before the closed gate and swings the axe back over its head. */
    private void drawRaise(Graphics2D g, double t, int width, int height) {
        if (outer != null) g.drawImage(outer, 0, 0, null);
        double raise = smooth(Math.min(1, t / RAISE_END));
        dim(g, 0.15 + 0.4 * raise, width, height);
        int px = (int) gateX - 26, py = (int) gateY + 30;
        drawAura(g, px, py, t, raise, 1);
        figure.draw(g, px, py, 1 + 0.2 * raise, -0.12 * raise, LIFT * raise, raise);
        if (t > RAISE_END) dim(g, (t - RAISE_END) / (BLACK_FULL - RAISE_END), width, height, Color.BLACK);
    }

    /** A beat of black with the axe edge glinting. */
    private void drawBlack(Graphics2D g, double t, int width, int height) {
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, width + 40, height + 40);
        double beat = Math.sin(Math.PI * (t - BLACK_FULL) / (CLOSE_START - BLACK_FULL));
        figure.silhouette(g, width / 2, height / 2 + 40, 7.5, LIFT, Math.max(0, beat));
    }

    /** Close-up on the gate: the axe falls, the gate bursts and the wall cracks apart. */
    private void drawCloseUp(Graphics2D graphics, double t, int width, int height) {
        graphics.setColor(Color.BLACK);
        graphics.fillRect(-20, -20, width + 40, height + 40);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(width / 2.0, height / 2.0 + 30);
        g.scale(ZOOM, ZOOM);
        g.translate(-gateX, -gateY);
        if (outer != null) g.drawImage(outer, 0, 0, null);
        double since = t - IMPACT;
        if (since >= 0) drawBreach(g, Math.min(1, since / 0.5), Math.max(0, 1 - since / 1.2));
        dim(g, since < 0 ? 0.45 : 0.45 * Math.max(0, 1 - since / 0.8), (int) gateX - 400, (int) gateY - 300, 800, 600);
        int px = (int) gateX - 50, py = (int) gateY + 20;
        double chop = t < CHOP ? 0 : smooth(Math.min(1, (t - CHOP) / (IMPACT - CHOP)));
        drawAura(g, px, py, t, since < 0 ? 1 : Math.max(0, 1 - since / 0.6), 1);
        figure.draw(g, px, py, 1.8, -0.12 + 0.28 * chop, LIFT + (SWING - LIFT) * chop, 1);
        if (since >= 0) {
            drawDebris(g, since);
            drawSlash(g, since);
        }
        g.dispose();
        if (since >= 0) {
            double flash = 0.9 * (1 - since / 0.3);
            if (flash > 0) dim(graphics, flash, width, height, new Color(255, 246, 255));
        }
        double fadeIn = 1 - (t - CLOSE_START) / 0.15;
        if (fadeIn > 0) dim(graphics, fadeIn, width, height, Color.BLACK);
        int bar = height / 9;
        graphics.setColor(Color.BLACK);
        graphics.fillRect(-20, -20, width + 40, bar + 20);
        graphics.fillRect(-20, height - bar, width + 40, bar + 20);
    }

    /** The wall gives way in white light, which then clears over the inner citadel. */
    private void drawWhite(Graphics2D g, double t, int width, int height) {
        double alpha;
        if (t < WHITE_START) return;
        if (t < WHITE_FULL) alpha = (t - WHITE_START) / (WHITE_FULL - WHITE_START);
        else alpha = 1 - (t - WHITE_FULL) / (HOLD_NANOS / 1e9 - WHITE_FULL);
        if (alpha > 0) dim(g, Math.min(1, alpha), width, height, new Color(255, 248, 240));
    }

    private void drawAura(Graphics2D g, int px, int py, double t, double strength, double fade) {
        for (int i = 0; i < 14; i++) {
            double cycle = (t * 1.4 + i / 14.0) % 1;
            double angle = i * 2.399;
            double radius = 90 * (1 - cycle);
            g.setComposite(AlphaComposite.SrcOver.derive((float) (fade * strength)));
            g.setColor(i % 4 == 0 ? Color.WHITE : AURA);
            int size = 2 + (i % 3);
            g.fillRect(px + (int) (Math.cos(angle) * radius), py + (int) (Math.sin(angle) * radius * 0.7), size, size);
        }
        g.setStroke(new BasicStroke(1));
        g.setComposite(AlphaComposite.SrcOver);
    }

    private void drawSlash(Graphics2D g, double since) {
        if (since > 0.35) return;
        double fade = 1 - since / 0.35;
        int cx = (int) gateX - 30, cy = (int) gateY + 26, r = 70;
        Graphics2D arc = (Graphics2D) g.create();
        arc.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, fade)));
        arc.setStroke(new BasicStroke(14, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        arc.setColor(AURA);
        arc.drawArc(cx - r, cy - r, r * 2, r * 2, 100, -120);
        arc.setStroke(new BasicStroke(5, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        arc.setColor(Color.WHITE);
        arc.drawArc(cx - r, cy - r, r * 2, r * 2, 100, -120);
        arc.dispose();
    }

    private void drawBreach(Graphics2D g, double reveal, double glow) {
        int x = (int) gateX, y = (int) gateY - 14;
        for (int[][] crack : cracks) {
            int shown = Math.max(1, (int) Math.round((crack.length - 1) * reveal));
            for (int i = 1; i <= shown; i++) {
                int[] a = crack[i - 1], b = crack[i];
                g.setStroke(new BasicStroke(1));
                g.setColor(LIP);
                g.drawLine(a[0], a[1] + 2, b[0], b[1] + 2);
                g.setStroke(new BasicStroke(i < 3 ? 4 : i < 6 ? 3 : 2));
                g.setColor(CRACK);
                g.drawLine(a[0], a[1], b[0], b[1]);
                if (glow > 0) {
                    g.setStroke(new BasicStroke(1));
                    g.setColor(new Color(AURA.getRed(), AURA.getGreen(), AURA.getBlue(), (int) (230 * glow)));
                    g.drawLine(a[0], a[1], b[0], b[1]);
                }
            }
        }
        g.setStroke(new BasicStroke(1));
        Polygon hole = new Polygon(
                new int[] {x - 21, x - 20, x - 15, x - 10, x - 3, x + 3, x + 9, x + 14, x + 19, x + 21, x + 20},
                new int[] {y + 37, y + 6, y - 10, y - 6, y - 18, y - 11, y - 19, y - 8, y - 3, y + 10, y + 37}, 11);
        g.setColor(new Color(26, 14, 30));
        g.fillPolygon(hole);
        g.setColor(new Color(58, 36, 62));
        g.fillPolygon(new int[] {x - 14, x - 6, x + 2, x + 12, x + 15, x + 14, x - 13},
                new int[] {y + 8, y - 3, y - 8, y - 4, y + 6, y + 37, y + 37}, 7);
        // Stubs of the shattered portcullis and splintered door planks at the edges of the hole.
        g.setColor(BAR);
        g.fillRect(x - 19, y + 4, 2, 14);
        g.fillRect(x - 13, y - 6, 2, 9);
        g.fillRect(x + 11, y - 4, 2, 11);
        g.fillRect(x + 17, y + 12, 2, 12);
        g.fillRect(x - 20, y + 20, 7, 2);
        g.fillRect(x + 13, y + 2, 7, 2);
        g.setColor(new Color(104, 66, 42));
        g.fillPolygon(new int[] {x - 21, x - 15, x - 21}, new int[] {y + 26, y + 31, y + 36}, 3);
        g.fillPolygon(new int[] {x + 20, x + 13, x + 20}, new int[] {y + 22, y + 28, y + 35}, 3);
        g.setColor(CRACK);
        g.drawPolygon(hole);
        if (glow > 0) {
            g.setColor(new Color(255, 214, 150, (int) (200 * glow)));
            g.drawPolygon(hole);
        }
        Random rubble = new Random(17);
        for (int i = 0; i < 16; i++) {
            int size = 3 + rubble.nextInt(5);
            int rx = x - 26 + rubble.nextInt(52), ry = y + 34 + rubble.nextInt(10) - size;
            g.setColor(i % 5 == 0 ? BAR : STONE[rubble.nextInt(3)]);
            g.fillRect(rx, ry, size, size);
            g.setColor(CRACK);
            g.drawRect(rx, ry, size, size);
        }
    }

    private void drawDebris(Graphics2D g, double since) {
        for (double[] piece : debris) {
            double life = piece[6];
            if (since > life) continue;
            double px = piece[0] + piece[2] * since;
            double py = piece[1] + piece[3] * since + 0.5 * 520 * since * since;
            double alpha = since > life - 0.3 ? (life - since) / 0.3 : 1;
            g.setComposite(AlphaComposite.SrcOver.derive((float) alpha));
            int size = (int) piece[4];
            g.setColor(STONE[(int) piece[5]]);
            g.fillRect((int) px, (int) py, size, size);
            g.setColor(CRACK);
            g.drawRect((int) px, (int) py, size, size);
        }
        double dust = Math.min(1, since / 0.8);
        g.setComposite(AlphaComposite.SrcOver.derive((float) (0.45 * (1 - dust))));
        g.setColor(new Color(190, 176, 160));
        for (int i = 0; i < 6; i++) {
            int r = (int) (14 + 36 * dust) + i * 3;
            int dx = (i - 2) * 14;
            g.fillOval((int) gateX + dx - r, (int) gateY + 14 - r / 2, r * 2, r);
        }
        g.setComposite(AlphaComposite.SrcOver);
    }

    private static void dim(Graphics2D g, double alpha, int width, int height) {
        dim(g, alpha, width, height, new Color(16, 8, 28));
    }

    private static void dim(Graphics2D g, double alpha, int width, int height, Color color) {
        dim(g, alpha, -20, -20, width + 40, height + 40, color);
    }

    private static void dim(Graphics2D g, double alpha, int x, int y, int width, int height) {
        dim(g, alpha, x, y, width, height, new Color(16, 8, 28));
    }

    private static void dim(Graphics2D g, double alpha, int x, int y, int width, int height, Color color) {
        if (alpha <= 0) return;
        Graphics2D layer = (Graphics2D) g.create();
        layer.setComposite(AlphaComposite.SrcOver.derive((float) Math.min(1, alpha)));
        layer.setColor(color);
        layer.fillRect(x, y, width, height);
        layer.dispose();
    }

    private static double smooth(double x) {
        return x * x * (3 - 2 * x);
    }

    private double seconds(long since) {
        return (clock.getAsLong() - since) / 1e9;
    }

    /** The Warden sprite split into body and axe so the axe can turn about the gripping hand. */
    private static final class Figure {
        private final BufferedImage body;
        private final BufferedImage axe;
        private final BufferedImage bodyGlow;
        private final BufferedImage axeGlow;
        private final BufferedImage bodyDark;
        private final BufferedImage axeDark;
        private final int size;
        private final double units;

        Figure(Sprite sprite) {
            size = 2 * sprite.halfWidth((double) GameConfig.SPRITE_PIXELS_PER_TILE / GameConfig.TILE_SIZE);
            units = 2.0 * sprite.halfWidth(1);
            BufferedImage whole = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = whole.createGraphics();
            sprite.drawInto(g, 0, 0, size, size);
            g.dispose();
            body = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            axe = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            double k = size / 224.0;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int argb = whole.getRGB(x, y);
                    boolean onAxe = x >= GRIP_X * k - 3 && y <= GRIP_Y * k;
                    (onAxe ? axe : body).setRGB(x, y, argb);
                }
            }
            bodyGlow = glow(body, AURA);
            axeGlow = glow(axe, AURA);
            bodyDark = glow(body, Color.BLACK);
            axeDark = glow(axe, Color.BLACK);
        }

        private static BufferedImage glow(BufferedImage source, Color color) {
            BufferedImage tinted = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
            int rgb = color.getRGB() & 0xffffff;
            for (int y = 0; y < source.getHeight(); y++) {
                for (int x = 0; x < source.getWidth(); x++) {
                    int alpha = source.getRGB(x, y) >>> 24;
                    tinted.setRGB(x, y, (alpha << 24) | rgb);
                }
            }
            return tinted;
        }

        /** Draws the figure with its feet-centre at (x, y) in map units, leaning and swinging in radians. */
        void draw(Graphics2D graphics, int x, int y, double scale, double lean, double swing, double rim) {
            Graphics2D g = place(graphics, x, y, scale);
            double k = size / 224.0;
            Graphics2D shadow = (Graphics2D) g.create();
            shadow.setComposite(AlphaComposite.SrcOver.derive(0.45f));
            shadow.setColor(Color.BLACK);
            shadow.fillOval((int) (40 * k), (int) (188 * k), (int) (150 * k), (int) (24 * k));
            shadow.dispose();
            g.rotate(lean, size / 2.0, 196 * k);
            layer(g, body, bodyGlow, rim, k);
            g.rotate(swing, GRIP_X * k, GRIP_Y * k);
            layer(g, axe, axeGlow, rim, k);
            g.dispose();
        }

        /** Draws only the glowing outline, for the beat of black. */
        void silhouette(Graphics2D graphics, int x, int y, double scale, double swing, double alpha) {
            if (alpha <= 0) return;
            Graphics2D g = place(graphics, x, y, scale);
            double k = size / 224.0;
            g.setComposite(AlphaComposite.SrcOver.derive((float) alpha));
            int step = (int) Math.max(2, 3 * k);
            int[][] around = {{-step, 0}, {step, 0}, {0, -step}, {0, step}};
            for (int[] o : around) g.drawImage(bodyGlow, o[0], o[1], null);
            Graphics2D blade = (Graphics2D) g.create();
            blade.rotate(swing, GRIP_X * k, GRIP_Y * k);
            for (int[] o : around) blade.drawImage(axeGlow, o[0], o[1], null);
            blade.dispose();
            g.setComposite(AlphaComposite.SrcOver);
            g.drawImage(blackOf(body), 0, 0, null);
            Graphics2D dark = (Graphics2D) g.create();
            dark.rotate(swing, GRIP_X * k, GRIP_Y * k);
            dark.drawImage(blackOf(axe), 0, 0, null);
            dark.dispose();
            // Two glowing eyes in the visor.
            g.setComposite(AlphaComposite.SrcOver.derive((float) alpha));
            g.setColor(AURA);
            g.fillRect((int) (120 * k), (int) (43 * k), (int) (7 * k), (int) (4 * k));
            g.fillRect((int) (130 * k), (int) (43 * k), (int) (7 * k), (int) (4 * k));
            g.setColor(Color.WHITE);
            g.fillRect((int) (122 * k), (int) (44 * k), (int) (3 * k), (int) (2 * k));
            g.fillRect((int) (132 * k), (int) (44 * k), (int) (3 * k), (int) (2 * k));
            g.dispose();
        }

        private Graphics2D place(Graphics2D graphics, int x, int y, double scale) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.scale(scale * units / size, scale * units / size);
            g.translate(-size / 2.0, -size / 2.0);
            return g;
        }

        private BufferedImage blackOf(BufferedImage image) {
            return image == body ? bodyDark : axeDark;
        }

        private static void layer(Graphics2D g, BufferedImage image, BufferedImage glow, double rim, double k) {
            if (rim > 0) {
                g.setComposite(AlphaComposite.SrcOver.derive((float) Math.min(1, rim)));
                int step = (int) Math.max(1, 1.5 * k);
                for (int[] o : new int[][] {{-step, 0}, {step, 0}, {0, -step}, {0, step}}) {
                    g.drawImage(glow, o[0], o[1], null);
                }
                g.setComposite(AlphaComposite.SrcOver);
            }
            g.drawImage(image, 0, 0, null);
        }
    }

    @Override public void onBlast(double x, double y) { }
    @Override public void onEnemyKilled(Enemy enemy) { }
    @Override public void onEnemyEscaped(Enemy enemy) { }
    @Override public void onWaveCleared(int wave) { }
    @Override public void onGameEnded(boolean victory) { }
}
