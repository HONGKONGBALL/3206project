/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Displays the selected tower's portrait, combat statistics and current refund.
 */
package towerdefense.ui;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import towerdefense.entity.Sprite;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.entity.tower.Tower;

final class ClimbTowerCard extends TowerCard {
    private static final long serialVersionUID = 1L;
    private static final int PAD = 6;
    private static final int PORTRAIT = 32;
    private static final int NAME_X = PORTRAIT + 2 * PAD;
    private static final int NAME_Y = 18;
    private static final int LEVEL_Y = 33;
    private static final int STATS_Y = 49;
    private static final int LINE_STEP = 13;
    private Sprite turret;
    private String name;
    private String level;
    private String stats;
    private String targeting;
    private String sell;

    @Override
    void showTower(Tower tower, int refund) {
        if (tower == null) {
            turret = null;
        } else {
            turret = tower.isElite() ? tower.getType().getEliteTurretSprite() : tower.getType().getTurretSprite();
            name = tower.getType().getDisplayName();
            level = tower.isElite() ? "Elite" : "Level " + tower.getLevel();
            stats = tower.getStatsLine();
            ClimbTower climb = (ClimbTower) tower;
            name = climb.getDisplayName();
            if (climb.getMastery() != null) {
                level = climb.getMastery().toString();
                turret = tower.getType().getEliteTurretSprite();
            }
            targeting = "Targeting: " + (tower.hasTargetModes() ? tower.getTargeting().getDisplayLabel()
                    : tower.aimsAtTargets() ? "Automatic" : "All in range");
            sell = "Sell: " + refund + " gold";
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;
        HudStyle.box(g, 0, 0, getWidth(), getHeight());
        g.setColor(HudStyle.dim());
        g.setFont(HudStyle.labelFont());
        if (turret == null) {
            HudStyle.centered(g, "No tower selected", getWidth(), HudStyle.baseline(g, getHeight()));
            return;
        }
        Sprite.CLIMB_TOWER_BASE.drawInto(g, PAD, PAD, PORTRAIT, PORTRAIT);
        turret.drawInto(g, PAD, PAD, PORTRAIT, PORTRAIT);
        g.drawString(level, NAME_X, LEVEL_Y);
        HudStyle.value(g);
        if (g.getFontMetrics().stringWidth(name) > getWidth() - NAME_X - PAD) g.setFont(HudStyle.labelFont());
        g.drawString(name, NAME_X, NAME_Y);
        g.setFont(HudStyle.labelFont());
        List<String> lines = wrap(stats, g.getFontMetrics());
        int y = STATS_Y;
        for (String line : lines) {
            g.drawString(line, PAD, y);
            y += LINE_STEP;
        }
        g.drawString(targeting, PAD, y);
        g.drawString(sell, PAD, y + LINE_STEP);
    }

    private List<String> wrap(String text, FontMetrics font) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            String line = "";
            for (String word : paragraph.split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (!line.isEmpty() && font.stringWidth(next) > getWidth() - 2 * PAD) {
                    lines.add(line);
                    line = word;
                } else {
                    line = next;
                }
            }
            lines.add(line);
        }
        return lines;
    }
}
