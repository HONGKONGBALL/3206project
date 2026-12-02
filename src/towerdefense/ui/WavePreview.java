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
    private static final int LANE_SPRITE_SIZE = 20;
    private static final int SPRITE_Y = 17;
    private final World world;
    private int selection = -1;

    WavePreview(World world) {
        this.world = world;
    }

    void highlight(int index) {
        selection = index;
        repaint();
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
        int lanes = world.getMap().getLanes().size();
        boolean marksVisible = world.getMap().hasDeclaredLanes();
        int size = marksVisible ? LANE_SPRITE_SIZE : SPRITE_SIZE;
        for (int i = 0; i < cells; i++) {
            SpawnGroup group = groups.get(i);
            String count = "x" + group.getCount();
            int width = getWidth() / cells;
            if (selection == i) {
                g.setColor(java.awt.Color.YELLOW);
                g.drawRect(i * width, SPRITE_Y - 1, width - 1, getHeight() - SPRITE_Y);
                g.setColor(HudStyle.light());
            }
            int countWidth = g.getFontMetrics().stringWidth(count);
            int labelWidth = Math.min(countWidth, width - size - 2);
            int x = i * width + (width - size - labelWidth) / 2;
            group.getType().getSprite().drawInto(g, x, SPRITE_Y, size, size);
            Graphics2D label = (Graphics2D) g.create();
            label.translate(x + size, SPRITE_Y);
            label.scale((double) labelWidth / countWidth, 1);
            label.drawString(count, 0, HudStyle.baseline(g, size));
            label.dispose();
            if (marksVisible) {
                drawLaneLabel(g, group, i, width, lanes);
            }
        }
    }

    private void drawLaneLabel(Graphics2D g, SpawnGroup group, int index, int width, int lanes) {
        StringBuilder marks = new StringBuilder();
        for (int j = 0; j < Math.min(group.getCount(), group.getType().isBoss() ? 1 : lanes); j++) {
            if (j > 0) {
                marks.append("/");
            }
            marks.append(group.lane(j, index, lanes) + 1);
        }
        String text = "Lane " + marks;
        Graphics2D laneLabel = (Graphics2D) g.create();
        laneLabel.translate(index * width + 1, getHeight() - 2);
        laneLabel.scale(Math.min(1, (width - 2.0) / g.getFontMetrics().stringWidth(text)), 1);
        laneLabel.drawString(text, 0, 0);
        laneLabel.dispose();
    }
}
