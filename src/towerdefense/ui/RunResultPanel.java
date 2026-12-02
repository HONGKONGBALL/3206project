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
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.RunConfig;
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
        name.setBounds(60, 324, 198, 32);
        submit.setBounds(268, 324, 130, 32);
        back.setBounds((getWidth() - GameConfig.TITLE_BUTTON_WIDTH) / 2, 422,
                GameConfig.TITLE_BUTTON_WIDTH, GameConfig.TITLE_BUTTON_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        HudStyle.climbBackground(g, getWidth(), getHeight());
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_HEADER_SIZE));
        HudStyle.centered(g, run.isVictory() ? "THE TOWER IS YOURS" : "THE CLIMB ENDS", getWidth(), 60);
        HudStyle.value(g);
        g.drawString(run.getDifficulty().getTitle() + " · " + run.getFloorsCleared() + "/" + RunConfig.floors()
                + " floors cleared", 60, 108);
        g.drawString("Battle points   " + run.getBattleScore(), 60, 143);
        g.drawString("Floors   " + run.getFloorsCleared() + " × " + RunConfig.FLOOR_SCORE, 60, 166);
        g.drawString("Shards   " + run.getShards() + " × " + RunConfig.SHARD_SCORE, 60, 189);
        if (run.isVictory()) g.drawString("Lives   " + Math.min(run.getLives(), run.getDifficulty().getLives()) + " × " + RunConfig.LIFE_SCORE + " (cap " + run.getDifficulty().getLives() + ")", 60, 212);
        g.drawString("Difficulty ×" + run.getDifficulty().getScoreFactor() + "     Total   " + run.getScore(), 60, 244);
        for (int i = 0; i < run.getRelics().size(); i++) {
            run.getRelics().get(i).getIcon().drawInto(g, 60 + (i % 15) * 24, 254 + (i / 15) * 23, 20, 20);
        }
        if (entering) g.drawString("Name for the high-score table", 60, 317);
        drawScores(g);
        g.drawString(error, 60, 392);
    }

    private void drawScores(Graphics2D g) {
        g.drawString("Climb high scores", 520, 108);
        g.setFont(HudStyle.labelFont());
        g.drawString("Score", 520, 138);
        g.drawString("Floors", 598, 138);
        g.drawString("Difficulty", 662, 138);
        g.drawString("Name", 770, 138);
        int y = 164;
        for (ClimbScore entry : scores) {
            g.drawString(Integer.toString(entry.getScore()), 520, y);
            g.drawString(Integer.toString(entry.getFloors()), 598, y);
            g.drawString(entry.getDifficulty().getTitle(), 662, y);
            g.drawString(entry.getName(), 770, y);
            y += 22;
        }
    }
}
