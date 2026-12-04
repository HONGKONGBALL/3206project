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
import java.util.StringJoiner;
import javax.swing.JComponent;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.map.PathRoute;

final class WavePreview extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int SPRITE_SIZE = 32;
    private static final int LANE_SPRITE_SIZE = 20;
    private static final int SPRITE_Y = 17;
    private static final int HEADER_X = 5;
    private static final int HEADER_BASELINE = 13;
    private final World world;
    private int selection = -1;

    WavePreview(World world) {
        this.world = world;
    }

    void highlight(int index) {
        selection = index;
        repaint();
    }

    private boolean countdown() {
        return world.getState() == GameState.BUILD || (world.getState() == GameState.PAUSED
                && (world.getSecondsToNextWave() > 0 || world.getCurrentWave() == 0));
    }

    int waveNumber() { return world.getCurrentWave() + (countdown() ? 1 : 0); }

    List<SpawnGroup> groups() {
        GameState state = world.getState();
        if (state == GameState.GAME_OVER || state == GameState.VICTORY || waveNumber() > world.getTotalWaves()) {
            return List.of();
        }
        return world.getWaveGroups(waveNumber());
    }

    int cellAt(int x, int y) {
        int cells = groups().size();
        if (x < 0 || y < SPRITE_Y || x >= getWidth() || y >= getHeight() || cells == 0) return -1;
        return Math.min(cells - 1, x / Math.max(1, getWidth() / cells));
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (world) {
            List<SpawnGroup> groups = groups();
            if (groups.isEmpty()) return;
            HudStyle.box(g, 0, 0, getWidth(), getHeight());
            HudStyle.header(g);
            g.drawString((countdown() ? "NEXT: WAVE " : "WAVE ") + waveNumber(), HEADER_X, HEADER_BASELINE);
            drawGroups((Graphics2D) g, groups);
        }
    }

    private void drawGroups(Graphics2D g, List<SpawnGroup> groups) {
        int cells = groups.size();
        g.setFont(HudStyle.labelFont());
        g.setColor(HudStyle.light());
        List<PathRoute> lanes = world.getMap().getLanes();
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

    private void drawLaneLabel(Graphics2D g, SpawnGroup group, int index, int width, List<PathRoute> lanes) {
        String text = world.getMap().phaseWave() > 0 ? "Lane " + (1 + group.lane(0, index, world.getMap()))
                : laneLabel(group, index, lanes);
        Graphics2D laneLabel = (Graphics2D) g.create();
        laneLabel.translate(index * width + 1, getHeight() - 2);
        laneLabel.scale(Math.min(1, (width - 2.0) / g.getFontMetrics().stringWidth(text)), 1);
        laneLabel.drawString(text, 0, 0);
        laneLabel.dispose();
    }

    static String laneLabel(SpawnGroup group, int index, List<PathRoute> lanes) {
        boolean[] seen = new boolean[lanes.size()];
        StringJoiner marks = new StringJoiner("/", "Lane ", "");
        for (int j = 0; j < Math.min(group.getCount(), lanes.size()); j++) {
            int lane = group.lane(j, index, lanes);
            if (!seen[lane]) {
                marks.add(Integer.toString(lane + 1));
                seen[lane] = true;
            }
        }
        return marks.toString();
    }
}
