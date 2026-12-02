/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Lays out the climb score breakdown, relic collection and leaderboard.
 */
package towerdefense.ui;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Relic;
import towerdefense.climb.run.RunConfig;
import towerdefense.core.GameConfig;
import towerdefense.io.ClimbScore;

final class ResultLayout {
    private static final int OUTCOME_BASELINE = 53;
    private static final int OUTER_MARGIN = 26;
    private static final int BOX_TOP = 72;
    private static final int BOX_HEIGHT = 331;
    private static final int SUMMARY_WIDTH = 440;
    private static final int TABLE_LEFT = 478;
    private static final int TEXT_LEFT = 48;
    private static final int SUMMARY_RIGHT = 440;
    private static final int SECTION_BASELINE = 102;
    private static final float SECTION_SIZE = 18f;
    private static final float TEXT_SIZE = 14f;
    private static final float TOTAL_SIZE = 17f;
    private static final float COLUMN_SIZE = 13f;
    private static final int LINE_HEIGHT = 21;
    private static final int BATTLE_BASELINE = 131;
    private static final int FLOOR_BASELINE = BATTLE_BASELINE + LINE_HEIGHT;
    private static final int SHARD_BASELINE = FLOOR_BASELINE + LINE_HEIGHT;
    private static final int LIFE_BASELINE = SHARD_BASELINE + LINE_HEIGHT;
    private static final int TOTAL_BASELINE = 224;
    private static final int RELIC_BASELINE = 253;
    private static final int RELIC_TOP = 261;
    private static final int RELIC_SIZE = 24;
    private static final int RELIC_COLUMN_WIDTH = 28;
    private static final int RELIC_ROW_HEIGHT = 26;
    private static final int RELICS_PER_ROW = 14;
    private static final int RANK_COLUMN = 498;
    private static final int SCORE_COLUMN = 546;
    private static final int FLOOR_COLUMN = 632;
    private static final int DIFFICULTY_COLUMN = 692;
    private static final int NAME_COLUMN = 775;
    private static final int TABLE_RIGHT_PADDING = 44;
    private static final int COLUMN_BASELINE = 132;
    private static final int FIRST_SCORE_BASELINE = 158;
    private static final int SCORE_ASCENT = 17;
    private static final int SCORE_ROW_HEIGHT = 25;
    private static final int SEED_BASELINE = 394;
    private static final int PROMPT_BASELINE = 337;
    private static final int EDITOR_TOP = 345;
    private static final int EDITOR_WIDTH = 226;
    private static final int EDITOR_HEIGHT = 30;
    private static final int SUBMIT_LEFT = 284;
    private static final int SUBMIT_WIDTH = 130;
    private static final int BACK_TOP = 422;
    private static final int ERROR_BASELINE = 419;
    private static final int ERROR_LEFT = 34;
    private static final int ERROR_PADDING = 64;

    private ResultLayout() { }

    static void arrange(int width, JComponent editorSlot, JButton submit, JButton back) {
        if (editorSlot != null) editorSlot.setBounds(TEXT_LEFT, EDITOR_TOP, EDITOR_WIDTH, EDITOR_HEIGHT);
        submit.setBounds(SUBMIT_LEFT, EDITOR_TOP, SUBMIT_WIDTH, EDITOR_HEIGHT);
        back.setBounds((width - GameConfig.TITLE_BUTTON_WIDTH) / 2, BACK_TOP,
                GameConfig.TITLE_BUTTON_WIDTH, GameConfig.TITLE_BUTTON_HEIGHT);
    }

    static void paint(Graphics2D g, int width, int height, ClimbRun run, List<ClimbScore> scores,
            boolean entering, String error, String hoverText) {
        HudStyle.climbBackground(g, width, height);
        g.setColor(HudStyle.light());
        g.setFont(HudStyle.labelFont().deriveFont(GameConfig.CLIMB_HEADER_SIZE));
        HudStyle.centered(g, run.isVictory() ? "THE TOWER IS YOURS" : "THE CLIMB ENDS", width, OUTCOME_BASELINE);
        HudStyle.box(g, OUTER_MARGIN, BOX_TOP, SUMMARY_WIDTH, BOX_HEIGHT);
        HudStyle.box(g, TABLE_LEFT, BOX_TOP, width - TABLE_LEFT - OUTER_MARGIN, BOX_HEIGHT);
        drawBreakdown(g, run);
        drawScores(g, width, scores);
        HudStyle.value(g);
        g.drawString("Seed  " + run.getSeed(), TEXT_LEFT, SEED_BASELINE);
        if (entering) {
            HudStyle.value(g);
            g.drawString("Name for the high-score table", TEXT_LEFT, PROMPT_BASELINE);
        }
        if (hoverText != null) {
            HudStyle.value(g);
            HudStyle.centered(g, fit(g.getFontMetrics(), hoverText, width - ERROR_PADDING), width,
                    height - g.getFontMetrics().getDescent());
        }
        if (!error.isEmpty()) {
            HudStyle.value(g);
            g.drawString(fit(g.getFontMetrics(), error, width - ERROR_PADDING), ERROR_LEFT, ERROR_BASELINE);
        }
    }

    private static void drawBreakdown(Graphics2D g, ClimbRun run) {
        HudStyle.value(g);
        g.setFont(HudStyle.labelFont().deriveFont(SECTION_SIZE));
        g.drawString(run.getDifficulty().getTitle() + " · " + run.getFloorsCleared() + "/"
                + RunConfig.floors() + " floors cleared", TEXT_LEFT, SECTION_BASELINE);
        g.setFont(HudStyle.labelFont().deriveFont(Font.PLAIN, TEXT_SIZE));
        scoreLine(g, "Battle points", String.valueOf(run.getBattleScore()), BATTLE_BASELINE);
        int floors = run.getFloorsCleared();
        scoreLine(g, "Floors   " + floors + " × " + RunConfig.FLOOR_SCORE,
                String.valueOf(floors * RunConfig.FLOOR_SCORE), FLOOR_BASELINE);
        scoreLine(g, "Shards   " + run.getShards() + " × " + RunConfig.SHARD_SCORE,
                String.valueOf(run.getShards() * RunConfig.SHARD_SCORE), SHARD_BASELINE);
        int lives = run.isVictory() ? Math.min(run.getLives(), run.getDifficulty().getLives()) : 0;
        scoreLine(g, "Victory lives   " + lives + " × " + RunConfig.LIFE_SCORE,
                String.valueOf(lives * RunConfig.LIFE_SCORE), LIFE_BASELINE);
        g.setFont(HudStyle.labelFont().deriveFont(TOTAL_SIZE));
        scoreLine(g, "Total   ×" + run.getDifficulty().getScoreFactor(), String.valueOf(run.getScore()), TOTAL_BASELINE);
        HudStyle.value(g);
        g.drawString("Relics   " + run.getRelics().size(), TEXT_LEFT, RELIC_BASELINE);
        for (int i = 0; i < run.getRelics().size(); i++) {
            Rectangle bounds = relicTile(i);
            run.getRelics().get(i).getIcon().drawInto(g, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    private static void scoreLine(Graphics2D g, String label, String value, int y) {
        g.drawString(label, TEXT_LEFT, y);
        g.drawString(value, SUMMARY_RIGHT - g.getFontMetrics().stringWidth(value), y);
    }

    private static void drawScores(Graphics2D g, int width, List<ClimbScore> scores) {
        HudStyle.value(g);
        g.setFont(HudStyle.labelFont().deriveFont(SECTION_SIZE));
        g.drawString("Climb high scores", RANK_COLUMN, SECTION_BASELINE);
        g.setFont(HudStyle.labelFont().deriveFont(COLUMN_SIZE));
        g.setColor(HudStyle.dim());
        g.drawString("Rank", RANK_COLUMN, COLUMN_BASELINE);
        g.drawString("Score", SCORE_COLUMN, COLUMN_BASELINE);
        g.drawString("Floors", FLOOR_COLUMN, COLUMN_BASELINE);
        g.drawString("Difficulty", DIFFICULTY_COLUMN, COLUMN_BASELINE);
        g.drawString("Name", NAME_COLUMN, COLUMN_BASELINE);
        g.setFont(HudStyle.labelFont().deriveFont(Font.PLAIN, TEXT_SIZE));
        g.setColor(HudStyle.light());
        for (int i = 0; i < scores.size(); i++) {
            ClimbScore entry = scores.get(i);
            int y = FIRST_SCORE_BASELINE + i * SCORE_ROW_HEIGHT;
            g.drawString(Integer.toString(i + 1), RANK_COLUMN, y);
            g.drawString(Integer.toString(entry.getScore()), SCORE_COLUMN, y);
            g.drawString(Integer.toString(entry.getFloors()), FLOOR_COLUMN, y);
            g.drawString(entry.getDifficulty().getTitle(), DIFFICULTY_COLUMN, y);
            g.drawString(fit(g.getFontMetrics(), entry.getName(), width - NAME_COLUMN - TABLE_RIGHT_PADDING), NAME_COLUMN, y);
        }
    }

    private static String fit(FontMetrics metrics, String text, int width) {
        if (metrics.stringWidth(text) <= width) return text;
        int end = 0;
        while (end < text.length()) {
            int next = text.offsetByCodePoints(end, 1);
            if (metrics.stringWidth(text.substring(0, next) + "…") > width) break;
            end = next;
        }
        return text.substring(0, end) + "…";
    }

    static String tooltip(MouseEvent event, List<Relic> relics, List<ClimbScore> scores) {
        Point point = event.getPoint();
        for (int i = 0; i < relics.size(); i++) {
            if (relicTile(i).contains(point)) {
                Relic relic = relics.get(i);
                return relic.getTitle() + " · " + relic.getDescription();
            }
        }
        int top = FIRST_SCORE_BASELINE - SCORE_ASCENT;
        if (point.x >= NAME_COLUMN && point.y >= top) {
            int row = (point.y - top) / SCORE_ROW_HEIGHT;
            if (row < scores.size()) return scores.get(row).getName();
        }
        return null;
    }

    private static Rectangle relicTile(int index) {
        return new Rectangle(TEXT_LEFT + index % RELICS_PER_ROW * RELIC_COLUMN_WIDTH,
                RELIC_TOP + index / RELICS_PER_ROW * RELIC_ROW_HEIGHT, RELIC_SIZE, RELIC_SIZE);
    }
}
