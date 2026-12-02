/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Displays the run's blueprints and keyboard-selectable relic inventory.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Relic;
import towerdefense.entity.tower.TowerType;

final class RunInventoryCard extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int COLUMNS = 6;
    private static final int PAD = 6;
    private static final int TITLE_BASELINE = 15;
    private static final int BLUEPRINT_Y = 20;
    private static final int BLUEPRINT_SIZE = 17;
    private static final int BLUEPRINT_X = 69;
    private static final int BLUEPRINT_STEP = 18;
    private static final int RELIC_LABEL = 51;
    private static final int GRID_Y = 54;
    private static final int CELL_HEIGHT = 21;
    private static final int ICON = 18;
    private final Runnable message;
    private boolean firstBuildUsed;
    private Difficulty difficulty = Difficulty.KNIGHT;
    private List<TowerType> blueprints = List.of();
    private List<Relic> relics = List.of();
    private int index;
    private int hover = -1;

    RunInventoryCard(Runnable message) {
        this.message = message;
        setFocusable(true);
        bind("LEFT", () -> step(-1, 0));
        bind("RIGHT", () -> step(1, 0));
        bind("UP", () -> step(0, -1));
        bind("DOWN", () -> step(0, 1));
        MouseAdapter pointer = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                int slot = slotAt(event);
                if (slot >= 0) select(slot);
                if (isShowing()) requestFocusInWindow();
            }

            @Override
            public void mouseMoved(MouseEvent event) { hover(slotAt(event)); }

            @Override
            public void mouseExited(MouseEvent event) { hover(-1); }
        };
        addMouseListener(pointer);
        addMouseMotionListener(pointer);
    }

    private int slotAt(MouseEvent event) {
        int col = Math.floorDiv(event.getX() - PAD, cellWidth());
        int row = Math.floorDiv(event.getY() - GRID_Y, CELL_HEIGHT);
        int slot = row * COLUMNS + col;
        return col >= 0 && col < COLUMNS && row >= 0 && slot < relics.size() ? slot : -1;
    }

    private void hover(int slot) {
        hover = slot;
        message.run();
        repaint();
    }

    private int highlighted() { return hover >= 0 ? hover : index; }

    void bind(String key, Runnable action) {
        registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke(key), WHEN_FOCUSED);
    }

    void display(Difficulty level, List<TowerType> types, List<Relic> collected) {
        difficulty = level;
        blueprints = List.copyOf(types);
        relics = List.copyOf(collected);
        select(0);
        if (isShowing()) requestFocusInWindow();
    }

    private void step(int dx, int dy) {
        int column = index % COLUMNS + dx;
        int row = index / COLUMNS + dy;
        int slot = row * COLUMNS + column;
        if (column >= 0 && column < COLUMNS && row >= 0 && slot < relics.size()) select(slot);
    }

    private void select(int slot) {
        index = slot;
        hover = -1;
        message.run();
        repaint();
    }

    String description() {
        if (relics.isEmpty()) return "Collect relics from spoils and camp.";
        Relic relic = relics.get(highlighted());
        String status = spent(relic) ? "Spent this floor. " : "";
        return relic.getTitle() + " · " + status + relic.getDescription();
    }

    void updateSpent(boolean used) {
        if (firstBuildUsed == used) return;
        firstBuildUsed = used;
        if (isVisible()) { message.run(); repaint(); }
    }

    private boolean spent(Relic relic) { return relic == Relic.QUARTERMASTER && firstBuildUsed; }

    private int cellWidth() { return (getWidth() - 2 * PAD) / COLUMNS; }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;
        HudStyle.box(g, 0, 0, getWidth(), getHeight());
        HudStyle.value(g);
        g.drawString("Run inventory", PAD, TITLE_BASELINE);
        HudStyle.header(g);
        String title = difficulty.getTitle();
        g.drawString(title, getWidth() - PAD - g.getFontMetrics().stringWidth(title), TITLE_BASELINE);
        g.drawString("Blueprints", PAD, BLUEPRINT_Y + TITLE_BASELINE);
        for (int i = 0; i < blueprints.size(); i++) {
            blueprints.get(i).getTurretSprite().drawInto(g, BLUEPRINT_X + i * BLUEPRINT_STEP,
                    BLUEPRINT_Y, BLUEPRINT_SIZE, BLUEPRINT_SIZE);
        }
        g.drawString("Relics  ·  " + relics.size(), PAD, RELIC_LABEL);
        for (int i = 0; i < relics.size(); i++) {
            int x = PAD + (i % COLUMNS) * cellWidth();
            int y = GRID_Y + (i / COLUMNS) * CELL_HEIGHT;
            if (i == highlighted()) {
                g.setColor(Color.YELLOW);
                g.drawRoundRect(x, y, cellWidth() - 1, CELL_HEIGHT - 1, PAD, PAD);
            }
            Relic relic = relics.get(i);
            relic.getIcon().drawInto(g, x + (cellWidth() - ICON) / 2, y + 1, ICON, ICON);
            if (spent(relic)) {
                HudStyle.header(g);
                int labelY = y + CELL_HEIGHT - 2;
                g.setColor(HudStyle.outline());
                g.fillRect(x + 1, labelY - g.getFontMetrics().getAscent(), cellWidth() - 2, g.getFontMetrics().getHeight());
                g.setColor(HudStyle.light());
                g.drawString("Spent", x + (cellWidth() - g.getFontMetrics().stringWidth("Spent")) / 2, labelY);
            }
        }
    }
}
