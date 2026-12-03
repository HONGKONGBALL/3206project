/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the current phase and the automatic wave countdown.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Locale;
import javax.swing.JComponent;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;

final class StateBlock extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final Color BUILD = new Color(140, 220, 120);
    private static final Color WAVE = new Color(255, 170, 80);
    private static final Color PAUSED = new Color(200, 200, 200);
    private static final Color VICTORY = new Color(255, 220, 90);
    private static final Color DEFEAT = new Color(255, 110, 100);
    private final World world;

    StateBlock(World world) {
        this.world = world;
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (world) {
            GameState state = world.getState();
            g.setColor(colour(state));
            g.setFont(HudStyle.labelFont());
            g.drawString(state.getDisplayLabel().toUpperCase(Locale.ROOT), 0, 11);
            double remaining = world.getSecondsToNextWave();
            if (state == GameState.BUILD && remaining > 0) {
                if (remaining == Double.POSITIVE_INFINITY) {
                    g.drawString("Press Space to start", 0, 26);
                    return;
                }
                int seconds = (int) Math.ceil(remaining - GameConfig.TIME_EPSILON);
                g.setColor(HudStyle.dim());
                g.drawString("Next wave in " + seconds + " s", 0, 26);
                g.setColor(HudStyle.fill());
                g.fillRect(0, getHeight() - 4, getWidth(), 4);
                g.setColor(BUILD);
                g.fillRect(0, getHeight() - 4, (int) Math.round(getWidth() * remaining / GameConfig.NEXT_WAVE_DELAY), 4);
            }
        }
    }

    private Color colour(GameState state) {
        if (state == GameState.BUILD) {
            return BUILD;
        }
        if (state == GameState.WAVE) {
            return WAVE;
        }
        if (state == GameState.PAUSED) {
            return PAUSED;
        }
        return state == GameState.VICTORY ? VICTORY : DEFEAT;
    }
}
