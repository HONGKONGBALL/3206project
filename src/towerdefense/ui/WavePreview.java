/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shows the scheduled enemy groups for the upcoming or active wave.
 */
package towerdefense.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JComponent;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;

final class WavePreview extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int MAX_CELLS = 4;
    private static final int SPRITE_SIZE = 32;
    private static final int SPRITE_Y = 17;
    private final World world;

    WavePreview(World world) {
        this.world = world;
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (world) {
            GameState state = world.getState();
            boolean next = state == GameState.BUILD;
            int number = world.getCurrentWave() + (next ? 1 : 0);
            if (number > world.getTotalWaves() || state == GameState.VICTORY || state == GameState.GAME_OVER) {
                return;
            }
            HudStyle.box(g, 0, 0, getWidth(), getHeight());
            HudStyle.header(g);
            g.drawString((next ? "NEXT: WAVE " : "WAVE ") + number, 5, 13);
            drawGroups((Graphics2D) g, world.getWaveGroups(number));
        }
    }

    private void drawGroups(Graphics2D g, List<SpawnGroup> groups) {
        int cells = Math.min(MAX_CELLS, groups.size());
        g.setFont(HudStyle.labelFont());
        g.setColor(HudStyle.light());
        for (int i = 0; i < cells; i++) {
            SpawnGroup group = groups.get(i);
            String count = "x" + group.getCount();
            int width = getWidth() / cells;
            int countWidth = g.getFontMetrics().stringWidth(count);
            int labelWidth = Math.min(countWidth, width - SPRITE_SIZE - 2);
            int x = i * width + (width - SPRITE_SIZE - labelWidth) / 2;
            group.getType().getSprite().drawInto(g, x, SPRITE_Y, SPRITE_SIZE, SPRITE_SIZE);
            Graphics2D label = (Graphics2D) g.create();
            label.translate(x + SPRITE_SIZE, SPRITE_Y);
            label.scale((double) labelWidth / countWidth, 1);
            label.drawString(count, 0, HudStyle.baseline(g, SPRITE_SIZE));
            label.dispose();
        }
    }
}
