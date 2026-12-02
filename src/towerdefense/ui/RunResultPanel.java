/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Shows the run score, collects qualifying names and presents the climb leaderboard.
 */
package towerdefense.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.climb.run.ClimbRun;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.ClimbScore;

/** The climb outcome, score breakdown and persistent leaderboard. */
final class RunResultPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ClimbRun run;
    private final ClimbHighScoreStore store;
    private NameField name;
    private final PixelButton submit = new PixelButton("Record score");
    private final JLabel confirmation = new JLabel("Score recorded.");
    private final PixelButton back = new PixelButton("Back to title");
    private List<ClimbScore> scores = List.of();
    private String error = "";
    private boolean entering;
    private String hoverText;

    RunResultPanel(ClimbRun run, File scoreFile, Runnable showTitle) {
        this.run = run;
        store = new ClimbHighScoreStore(scoreFile);
        setLayout(null);
        setFocusable(true);
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                hoverText = ResultLayout.tooltip(event, run.getRelics(), scores);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) { hoverText = null; repaint(); }
        };
        addMouseListener(hover);
        addMouseMotionListener(hover);
        loadRanking();
        configureControls(showTitle);
        refreshResult(false);
    }

    private void loadRanking() {
        try {
            scores = store.load();
            entering = !run.getCommands().isReplay() && store.qualifies(run.getScore(), run.getFloorsCleared());
        } catch (IOException | ConfigFormatException e) {
            error = e.getMessage();
        }
    }

    private void configureControls(Runnable showTitle) {
        confirmation.setForeground(HudStyle.light());
        confirmation.setFont(HudStyle.labelFont());
        add(confirmation);
        back.setFocusable(true);
        back.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
        back.getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
        back.addActionListener(e -> {
            if (!entering || save()) showTitle.run();
        });
        add(back);
        if (entering) addEditor();
    }

    private void addEditor() {
        name = new NameField();
        name.getAccessibleContext().setAccessibleName("Name for the high-score table");
        submit.addActionListener(e -> save());
        name.addActionListener(e -> save());
        // Finish the name on release so the same physical key cannot activate Back.
        name.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "none");
        name.registerKeyboardAction(e -> save(), KeyStroke.getKeyStroke("released ENTER"), WHEN_FOCUSED);
        add(name);
        add(submit);
    }

    List<ClimbScore> displayedScores() { return scores; }

    JComponent entryFocus() { return entering ? name : back; }

    void focusName() {
        JComponent target = entryFocus();
        if (!target.isShowing()) return;
        target.requestFocusInWindow();
        if (entering) name.selectAll();
    }

    private boolean save() {
        if (!entering) return true;
        ClimbScore score = new ClimbScore(run.getScore(), run.getFloorsCleared(),
                run.getDifficulty(), name.getText());
        try {
            scores = store.add(score);
            entering = false;
            error = "";
        } catch (IOException | ConfigFormatException e) {
            error = e.getMessage();
        }
        if (!entering) {
            focusName();
            name.setVisible(false);
            remove(name);
            name = null;
            submit.setVisible(false);
            remove(submit);
        }
        refreshResult(!entering);
        return !entering;
    }

    private void refreshResult(boolean recorded) {
        confirmation.setVisible(recorded);
        hoverText = null;
        ScreenRefresh.refresh(this);
    }

    /** Positions the name editor and result actions inside the battle viewport. */
    @Override
    public void doLayout() {
        ResultLayout.arrange(getWidth(), confirmation, submit, back);
        if (entering) name.setBounds(confirmation.getBounds());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        ResultLayout.paint((Graphics2D) graphics, getWidth(), getHeight(), run, scores, entering, error, hoverText);
    }
}
