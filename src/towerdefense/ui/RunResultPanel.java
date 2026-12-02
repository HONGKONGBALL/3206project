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
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import towerdefense.climb.run.ClimbRun;
import towerdefense.core.GameConfig;
import towerdefense.exception.ConfigFormatException;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.ClimbScore;

/** The climb outcome, score breakdown and persistent leaderboard. */
final class RunResultPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ClimbRun run;
    private final ClimbHighScoreStore store;
    private final JTextField name = new JTextField("Player");
    private final PixelButton submit = new PixelButton("Record score");
    private final PixelButton back = new PixelButton("Back to title");
    private List<ClimbScore> scores = List.of();
    private String error = "";
    private boolean entering;

    RunResultPanel(ClimbRun run, File root, Runnable showTitle) {
        this.run = run;
        store = new ClimbHighScoreStore(new File(root, "data/climb-scores.txt"));
        setLayout(null);
        setFocusable(true);
        setToolTipText("Climb high scores");
        try {
            scores = store.load();
            entering = scores.size() < GameConfig.HIGH_SCORE_LIMIT || run.getScore() > scores.get(scores.size() - 1).getScore();
        } catch (IOException | ConfigFormatException e) {
            error = e.getMessage();
        }
        name.setVisible(entering);
        name.getAccessibleContext().setAccessibleName("Name for the high-score table");
        submit.setVisible(entering);
        back.addActionListener(e -> {
            if (!entering || save()) showTitle.run();
        });
        submit.addActionListener(e -> save());
        name.addActionListener(e -> save());
        add(back);
        add(name);
        add(submit);
        registerKeyboardAction(e -> {
            if (entering) save();
            else showTitle.run();
        }, KeyStroke.getKeyStroke("ENTER"), WHEN_IN_FOCUSED_WINDOW);
    }

    void focusName() {
        if (entering) {
            name.requestFocusInWindow();
            name.selectAll();
        }
    }

    private boolean save() {
        if (!entering) return true;
        ClimbScore score = new ClimbScore(run.getScore(), run.getFloorsCleared(),
                run.getDifficulty(), name.getText());
        try {
            scores = store.add(score);
            entering = false;
            name.setVisible(false);
            submit.setVisible(false);
            requestFocusInWindow();
            error = "";
        } catch (IOException | ConfigFormatException e) {
            error = e.getMessage();
        }
        repaint();
        return !entering;
    }

    /** Positions the name editor and result actions inside the battle viewport. */
    @Override
    public void doLayout() {
        ResultLayout.arrange(getWidth(), name, submit, back);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        ResultLayout.paint((Graphics2D) graphics, getWidth(), getHeight(), run, scores, entering, error);
    }

    /** Identifies the relic or leaderboard name under the pointer. */
    @Override
    public String getToolTipText(MouseEvent event) {
        return ResultLayout.tooltip(event, run.getRelics(), scores);
    }
}
