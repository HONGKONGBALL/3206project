/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Keeps a static drawing pre-rendered at device resolution so each frame is a plain copy.
 */
package towerdefense.map;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Caches a drawing that never changes between frames (a scaled painting, a grid, a soft shadow).
 * Drawing it through a scaling transform every frame resamples every pixel; drawing the cached
 * device-resolution copy is an unscaled block copy.
 */
public final class LayerCache {
    private static final int SCALE_ONLY = AffineTransform.TYPE_TRANSLATION
            | AffineTransform.TYPE_UNIFORM_SCALE | AffineTransform.TYPE_GENERAL_SCALE;
    private final boolean opaque;
    private BufferedImage image;
    private double scaleX;
    private double scaleY;

    /** Creates a cache for a drawing with transparent parts. */
    public LayerCache() {
        this(false);
    }

    /** Creates a cache; an opaque drawing that covers its whole box is copied without blending. */
    public LayerCache(boolean opaque) {
        this.opaque = opaque;
    }

    /** Forgets the cached copy, for example after the source painting changes. */
    public void invalidate() {
        image = null;
    }

    /**
     * Draws {@code painter}'s output for the user-space box at (x, y) of size width × height.
     * Falls back to painting directly when the transform rotates or shears.
     */
    public void draw(Graphics2D g, double x, double y, int width, int height, Consumer<Graphics2D> painter) {
        AffineTransform transform = g.getTransform();
        double sx = transform.getScaleX();
        double sy = transform.getScaleY();
        if ((transform.getType() & ~SCALE_ONLY) != 0 || sx <= 0 || sy <= 0) {
            Graphics2D direct = (Graphics2D) g.create();
            direct.translate(x, y);
            painter.accept(direct);
            direct.dispose();
            return;
        }
        if (image == null || sx != scaleX || sy != scaleY) {
            int deviceWidth = Math.max(1, (int) Math.round(width * sx));
            int deviceHeight = Math.max(1, (int) Math.round(height * sy));
            BufferedImage fresh = new BufferedImage(deviceWidth, deviceHeight,
                    opaque ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D layer = fresh.createGraphics();
            layer.setRenderingHints(g.getRenderingHints());
            layer.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            layer.scale(sx, sy);
            painter.accept(layer);
            layer.dispose();
            image = fresh;
            scaleX = sx;
            scaleY = sy;
        }
        Point2D origin = transform.transform(new Point2D.Double(x, y), null);
        g.setTransform(AffineTransform.getTranslateInstance(Math.round(origin.getX()), Math.round(origin.getY())));
        g.drawImage(image, 0, 0, null);
        g.setTransform(transform);
    }
}
