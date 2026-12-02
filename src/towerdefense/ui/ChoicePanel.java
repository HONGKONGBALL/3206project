/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the doors or relics offered to the player.
 */
package towerdefense.ui;

import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;
import towerdefense.rogue.Choice;
import towerdefense.rogue.RunState;

/** Presents the current choices and the resources carried through the climb. */
final class ChoicePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final String header;
    private final RunState run;

    ChoicePanel(String header, List<? extends Choice> choices, RunState run, IntConsumer choose) {
        this.header = header;
        this.run = run;
        setLayout(null);
        for (int i = 0; i < choices.size(); i++) {
            int index = i;
            String key = Integer.toString(i + 1);
            Card card = new Card(choices.get(i), key);
            card.addActionListener(event -> choose.accept(index));
            add(card);
            registerKeyboardAction(event -> choose.accept(index), KeyStroke.getKeyStroke(key),
                    WHEN_IN_FOCUSED_WINDOW);
        }
    }

    /** Centres the available cards as one row. */
    @Override
    public void doLayout() {
        int width = GameConfig.CLIMB_CARD_WIDTH;
        int height = GameConfig.CLIMB_CARD_HEIGHT;
        int stride = width + GameConfig.CLIMB_CARD_GAP;
        int x = (getWidth() - getComponentCount() * stride + GameConfig.CLIMB_CARD_GAP) / 2;
        for (int i = 0; i < getComponentCount(); i++) {
            getComponent(i).setBounds(x + i * stride, (getHeight() - height) / 2, width, height);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        HudStyle.climbBackground(g, getWidth(), getHeight());
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_HEADER_SIZE));
        HudStyle.centered(g, header, getWidth(), GameConfig.CLIMB_HEADER_Y);
        HudStyle.value(g);
        String status = "Lives " + run.getLives() + "   ·   Score " + run.getScore() + "   ·   Relics:";
        int width = g.getFontMetrics().stringWidth(status);
        int x = (getWidth() - width - GameConfig.CLIMB_ICON_GAP - HudStyle.relicRowWidth(run.getRelics())) / 2;
        int y = getHeight() - GameConfig.CLIMB_STATUS_MARGIN;
        g.drawString(status, x, y + HudStyle.baseline(g, GameConfig.CLIMB_RELIC_ICON));
        HudStyle.relicRow(g, run.getRelics(), x + width + GameConfig.CLIMB_ICON_GAP, y);
    }

    /** Paints a selectable card using the button's mouse rollover state. */
    private static final class Card extends JButton {
        private static final long serialVersionUID = 1L;
        private final Choice choice;
        private final String key;

        Card(Choice choice, String key) {
            super(choice.getTitle());
            this.choice = choice;
            this.key = key;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusable(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics;
            int inset = GameConfig.CLIMB_CARD_INSET;
            int size = GameConfig.CLIMB_CARD_ICON;
            HudStyle.box(g, 0, 0, getWidth(), getHeight());
            g.setColor(HudStyle.light());
            if (getModel().isRollover()) {
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            }
            HudStyle.value(g);
            g.drawString(key, inset, inset + g.getFontMetrics().getAscent());
            choice.getIcon().drawInto(g, (getWidth() - size) / 2, inset, size, size);
            g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_CARD_TITLE_SIZE));
            int y = inset + size + inset + g.getFontMetrics().getAscent();
            HudStyle.centered(g, choice.getTitle(), getWidth(), y);
            HudStyle.value(g);
            drawDescription(g, y + inset + g.getFontMetrics().getAscent());
        }

        private void drawDescription(Graphics g, int y) {
            FontMetrics metrics = g.getFontMetrics();
            int width = getWidth() - 2 * GameConfig.CLIMB_CARD_INSET;
            String line = "";
            for (String word : choice.getDescription().split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (metrics.stringWidth(next) > width && !line.isEmpty()) {
                    HudStyle.centered(g, line, getWidth(), y);
                    y += metrics.getHeight();
                    line = word;
                } else {
                    line = next;
                }
            }
            HudStyle.centered(g, line, getWidth(), y);
        }
    }
}
