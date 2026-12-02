/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the final outcome and resources of a Tower Climb run.
 */
package towerdefense.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import towerdefense.core.GameConfig;
import towerdefense.rogue.RunState;

/** Shows the completed climb and returns the player to the title. */
final class RunResultPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final RunState run;
    private final PixelButton back = new PixelButton("Back to title");

    RunResultPanel(RunState run, Runnable showTitle) {
        this.run = run;
        setLayout(null);
        back.addActionListener(event -> showTitle.run());
        add(back);
        registerKeyboardAction(event -> showTitle.run(), KeyStroke.getKeyStroke("released ENTER"),
                WHEN_IN_FOCUSED_WINDOW);
    }

    /** Centres the return button below the result. */
    @Override
    public void doLayout() {
        back.setBounds((getWidth() - GameConfig.TITLE_BUTTON_WIDTH) / 2, GameConfig.CLIMB_RESULT_BUTTON_Y,
                GameConfig.TITLE_BUTTON_WIDTH, GameConfig.TITLE_BUTTON_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        HudStyle.climbBackground(g, getWidth(), getHeight());
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_HEADER_SIZE));
        HudStyle.centered(g, run.isWon() ? "THE TOWER IS YOURS" : "THE CLIMB ENDS",
                getWidth(), GameConfig.CLIMB_RESULT_HEADER_Y);
        HudStyle.value(g);
        int y = GameConfig.CLIMB_RESULT_DETAIL_Y;
        HudStyle.centered(g, "Floors cleared: " + run.getFloorsCleared() + " of " + GameConfig.ROGUE_FLOORS,
                getWidth(), y);
        y += GameConfig.CLIMB_RESULT_LINE_GAP;
        HudStyle.centered(g, "Score: " + run.getScore(), getWidth(), y);
        HudStyle.relicRow(g, run.getRelics(), (getWidth() - HudStyle.relicRowWidth(run.getRelics())) / 2,
                y + GameConfig.CLIMB_RESULT_LINE_GAP);
    }
}
