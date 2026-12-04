/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the Wraith climb form.
 */
package towerdefense.climb.enemy;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.GameConfig;
import towerdefense.map.PathRoute;

/** The Wraith form of the climb roster. */
public final class Wraith extends ClimbEnemy {
    private static final int SOLID = ClimbConfig.ticks(ClimbConfig.SOLID_TIME);
    private static final int PERIOD = SOLID + ClimbConfig.ticks(ClimbConfig.PHASE_TIME);

    /** Spawns this form with its wave statistics. */
    public Wraith(PathRoute route, WaveStats stats) {
        super(Form.WRAITH, route, stats);
    }

    /** Allows targeting only during the solid phase. */
    @Override
    public boolean isTargetable() {
        return super.isTargetable() && ageTicks() % PERIOD < SOLID;
    }

    /** Returns the fraction elapsed in the shimmer leading into the next solid phase. */
    public double getShimmerProgress() {
        double left = (PERIOD - ageTicks() % PERIOD) * GameConfig.STEP;
        return Math.max(0, 1 - left / ClimbConfig.SHIMMER_TIME);
    }

    /** Draws the phased sprite with a shimmer before materialization. */
    @Override
    public void render(Graphics2D graphics, int columns) {
        if (isTargetable()) {
            super.render(graphics, columns);
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive(ClimbConfig.PHASE_ALPHA));
        super.render(g, columns);
        int frame = getWalkFrame();
        double left = (PERIOD - ageTicks() % PERIOD) * GameConfig.STEP;
        if (left <= ClimbConfig.SHIMMER_TIME + GameConfig.TIME_EPSILON) {
            double glow = Math.sin(Math.PI * left / ClimbConfig.SHIMMER_TIME);
            getSprite().drawTinted(g, getX(), getY(), getHeading(), paintedScale(), Color.WHITE,
                    ClimbConfig.PHASE_ALPHA * glow * glow, isMirrored(), frame);
        }
        if (isAlive()) {
            g.setComposite(AlphaComposite.SrcOver);
            getSprite().drawPhaseOverlay(g, getX(), getY(), getHeading(), paintedScale(), isMirrored(), frame);
        }
        g.dispose();
    }
}
