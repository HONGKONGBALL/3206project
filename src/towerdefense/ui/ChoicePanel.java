/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the doors or relics offered to the player.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;

/** Presents the current choices and the resources carried through the climb. */
final class ChoicePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final String header;
    private final String status;
    private final int cardCount;
    private final JPanel actions = new JPanel();

    ChoicePanel(String header, String status, List<RunCard> choices) {
        this.header = header;
        this.status = status;
        cardCount = choices.size();
        setLayout(null);
        actions.setOpaque(false);
        for (int i = 0; i < choices.size(); i++) {
            RunCard choice = choices.get(i);
            String key = Integer.toString(i + 1);
            Card card = new Card(choice, key);
            card.addActionListener(event -> choice.choose());
            card.setEnabled(choice.isEnabled());
            add(card);
            bind(key, card);
        }
        add(actions);
    }

    void action(String key, String text, boolean enabled, Runnable perform) {
        PixelButton button = new PixelButton(text);
        button.setPreferredSize(new java.awt.Dimension(200, 30));
        button.setEnabled(enabled);
        button.addActionListener(e -> perform.run());
        actions.add(button);
        bind(key, button);
    }

    private void bind(String key, JButton button) {
        registerKeyboardAction(e -> {
            if (button.isEnabled()) button.doClick(0);
        }, KeyStroke.getKeyStroke(key), WHEN_IN_FOCUSED_WINDOW);
    }

    /** Centres the available cards as one row. */
    @Override
    public void doLayout() {
        int width = Math.min(GameConfig.CLIMB_CARD_WIDTH,
                (getWidth() - (cardCount + 1) * GameConfig.CLIMB_CARD_GAP) / Math.max(1, cardCount));
        int height = GameConfig.CLIMB_CARD_HEIGHT;
        int stride = width + GameConfig.CLIMB_CARD_GAP;
        int x = (getWidth() - cardCount * stride + GameConfig.CLIMB_CARD_GAP) / 2;
        for (int i = 0; i < cardCount; i++) {
            getComponent(i).setBounds(x + i * stride, (getHeight() - height) / 2, width, height);
        }
        actions.setBounds(0, (getHeight() + height) / 2 + 5, getWidth(), 46);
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
        HudStyle.centered(g, status, getWidth(), getHeight() - GameConfig.CLIMB_STATUS_MARGIN);
    }

    /** Paints a selectable card using the button's mouse rollover state. */
    private static final class Card extends JButton {
        private static final long serialVersionUID = 1L;
        private final RunCard choice;
        private final String key;

        Card(RunCard choice, String key) {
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
            int size = GameConfig.CLIMB_CARD_ICON - 12;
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
            while (g.getFontMetrics().stringWidth(choice.getTitle()) > getWidth() - 12) {
                g.setFont(g.getFont().deriveFont(g.getFont().getSize2D() - 1));
            }
            HudStyle.centered(g, choice.getTitle(), getWidth(), y);
            HudStyle.value(g);
            g.setFont(HudStyle.labelFont().deriveFont(13f));
            drawDescription(g, y + g.getFontMetrics().getHeight());
            if (!isEnabled()) {
                g.setColor(new Color(0, 0, 0, 115));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }

        private void drawDescription(Graphics g, int y) {
            List<String> lines = wrap(g.getFontMetrics());
            while (y + (lines.size() - 1) * g.getFontMetrics().getHeight() > getHeight() - 6) {
                g.setFont(g.getFont().deriveFont(g.getFont().getSize2D() - 1));
                lines = wrap(g.getFontMetrics());
            }
            for (String line : lines) {
                HudStyle.centered(g, line, getWidth(), y);
                y += g.getFontMetrics().getHeight();
            }
        }

        private List<String> wrap(FontMetrics metrics) {
            List<String> lines = new java.util.ArrayList<>();
            int width = getWidth() - 2 * GameConfig.CLIMB_CARD_INSET;
            String line = "";
            for (String word : choice.getDescription().split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (metrics.stringWidth(next) > width && !line.isEmpty()) {
                    lines.add(line);
                    line = word;
                } else {
                    line = next;
                }
            }
            lines.add(line);
            return lines;
        }
    }
}
