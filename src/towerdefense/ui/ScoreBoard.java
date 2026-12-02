/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Collects the player's name and draws the final leaderboard.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.HighScoreStore;
import towerdefense.io.ScoreEntry;

/** The end screen's leaderboard, owned by the event dispatch thread. */
final class ScoreBoard {
    private final HighScoreStore store = new HighScoreStore(new File(GameConfig.SCORE_FILE));
    private List<ScoreEntry> entries = Collections.emptyList();
    private ScoreEntry current;

    void record(Component parent, int score, int waves) throws IOException, ConfigFormatException {
        if (!parent.isShowing()) return;
        String answer = askName(parent);
        String name = answer == null ? "" : answer.replace(',', ' ').strip();
        current = new ScoreEntry(name.isEmpty() ? "Player" : name, score, waves, LocalDate.now().toString());
        entries = store.add(current);
    }

    private String askName(Component parent) {
        NameField editor = new NameField();
        editor.setColumns(20);
        JOptionPane prompt = new JOptionPane(new Object[]{"Name for the high-score table:", editor},
                JOptionPane.QUESTION_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        editor.addActionListener(event -> prompt.setValue(JOptionPane.OK_OPTION));
        JDialog dialog = prompt.createDialog(parent, UIManager.getString("OptionPane.inputDialogTitle"));
        GameInput.disableMethods(dialog);
        SwingUtilities.invokeLater(() -> {
            if (editor.isShowing()) {
                editor.requestFocusInWindow();
                editor.selectAll();
            }
        });
        dialog.setVisible(true);
        dialog.dispose();
        return Integer.valueOf(JOptionPane.OK_OPTION).equals(prompt.getValue()) ? editor.getText() : null;
    }

    boolean hasFinished() {
        return current != null;
    }

    void reset() {
        current = null;
        entries = Collections.emptyList();
    }

    void draw(Graphics2D g, int center) {
        if (entries.isEmpty()) {
            return;
        }
        g.setFont(g.getFont().deriveFont(Font.BOLD, 18f));
        g.drawString("High scores", center - 235, 150);
        g.setFont(g.getFont().deriveFont(Font.PLAIN, 15f));
        g.drawString("Rank    Name", center - 235, 174);
        g.drawString("Score", center, 174);
        g.drawString("Waves", center + 75, 174);
        g.drawString("Date", center + 150, 174);
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry entry = entries.get(i);
            int y = 198 + 22 * i;
            g.setColor(entry == current ? Color.YELLOW : Color.WHITE);
            g.drawString((entry == current ? "> " : "") + (i + 1), center - 235, y);
            Graphics2D name = (Graphics2D) g.create();
            name.clipRect(center - 183, y - 17, 175, 22);
            name.drawString(entry.getName(), center - 183, y);
            name.dispose();
            g.drawString(Integer.toString(entry.getScore()), center, y);
            g.drawString(Integer.toString(entry.getWavesCleared()), center + 75, y);
            g.drawString(entry.getDate(), center + 150, y);
        }
        g.setColor(Color.WHITE);
    }
}
