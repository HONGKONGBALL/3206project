/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shakes the map and flashes the base-hit warning on the event dispatch thread.
 */
package towerdefense.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.function.LongSupplier;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.entity.enemy.Enemy;

/** Uses elapsed UI time to draw short responses to game events. */
final class ScreenFeedback implements GameListener {
    private static final Color FLASH = new Color(215, 32, 30, 88);
    private final LongSupplier clock;
    private long shakeStart;
    private double strength;
    private boolean flashing;
    private long flashStart;

    ScreenFeedback(LongSupplier clock) {
        this.clock = clock;
    }

    void shake(double strengthPixels) {
        shakeStart = clock.getAsLong();
        strength = strengthPixels;
    }

    void applyShake(Graphics2D g) {
        double progress = (clock.getAsLong() - shakeStart) / (double) GameConfig.SCREEN_FEEDBACK_NANOS;
        if (strength > 0 && progress < 1) {
            double amplitude = strength * (1 - progress);
            double phase = 2 * Math.PI * progress;
            g.translate(amplitude * Math.sin(phase * GameConfig.SHAKE_X_CYCLES),
                    amplitude * Math.cos(phase * GameConfig.SHAKE_Y_CYCLES));
        }
    }

    void drawFlash(Graphics2D graphics, int width, int height) {
        if (flashing) {
            double progress = (clock.getAsLong() - flashStart) / (double) GameConfig.SCREEN_FEEDBACK_NANOS;
            if (progress >= 1) {
                flashing = false;
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - progress)));
            g.setColor(FLASH);
            g.fillRect(0, 0, width, height);
            g.dispose();
        }
    }

    /** Shakes the map when a heavy enemy is defeated. */
    @Override
    public void onEnemyKilled(Enemy enemy) {
        double pixels = GameConfig.SHAKE_PER_LIFE_PX * (enemy.getLivesCost() - 1);
        if (pixels > 0) {
            SwingUtilities.invokeLater(() -> shake(pixels));
        }
    }

    /** Starts the shake and red flash for a base hit. */
    @Override
    public void onEnemyEscaped(Enemy enemy) {
        double pixels = GameConfig.ESCAPE_SHAKE_PX + GameConfig.SHAKE_PER_LIFE_PX * enemy.getLivesCost();
        SwingUtilities.invokeLater(() -> {
            shake(pixels);
            flashStart = clock.getAsLong();
            flashing = true;
        });
    }

    /** Receives the wave-clear notification. */
    @Override
    public void onWaveCleared(int wave) {
    }

    /** Starts a strong shake on defeat. */
    @Override
    public void onGameEnded(boolean victory) {
        if (!victory) {
            SwingUtilities.invokeLater(() -> shake(GameConfig.DEFEAT_SHAKE_PX));
        }
    }

    /** Receives a shell impact at the given map position. */
    @Override
    public void onBlast(double x, double y) {
        SwingUtilities.invokeLater(() -> shake(GameConfig.BLAST_SHAKE_PX));
    }
}
