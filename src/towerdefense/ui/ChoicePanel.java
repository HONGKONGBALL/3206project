/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the doors or relics offered to the player.
 */
package towerdefense.ui;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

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
        button.setPreferredSize(ChoiceLayout.actionSize());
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
        ChoiceLayout.arrange(this, cardCount, actions);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        ChoiceLayout.header((Graphics2D) graphics, getWidth(), getHeight(), header, status);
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
            getAccessibleContext().setAccessibleDescription(choice.getSubtitle() + " " + choice.getDescription());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusable(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            ChoiceLayout.card((Graphics2D) graphics, this, choice, key);
        }
    }
}
