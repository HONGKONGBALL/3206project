/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Displays the selected tower's portrait and combat statistics.
 */
package towerdefense.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import towerdefense.entity.Sprite;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.entity.tower.Tower;

final class TowerCard extends JComponent {
    private static final long serialVersionUID = 1L;
    private Sprite turret;
    private String name;
    private String level;
    private final String[] details = new String[5];

    void showTower(Tower tower) {
        if (tower == null) {
            turret = null;
        } else {
            turret = tower.isElite() ? tower.getType().getEliteTurretSprite() : tower.getType().getTurretSprite();
            name = tower.getType().getDisplayName();
            level = tower.isElite() ? "Elite" : "Level " + tower.getLevel();
            if (tower instanceof ClimbTower) {
                ClimbTower climb = (ClimbTower) tower;
                name = climb.getDisplayName();
                if (climb.getMastery() != null) {
                    level = climb.getMastery().toString();
                    turret = tower.getType().getEliteTurretSprite();
                }
            }
            details[0] = tower.getStatsLine();
            details[1] = "Range: " + tower.getRange() + " tiles";
            details[2] = "Interval: " + tower.getInterval() + " s";
            details[3] = "Targeting: " + (tower.hasTargetModes() ? tower.getTargeting().getDisplayLabel()
                    : tower.aimsAtTargets() ? "Automatic" : "All in range");
            details[4] = "Sell: " + tower.getSellValue() + " gold";
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        HudStyle.box(g, 0, 0, getWidth(), getHeight());
        g.setColor(HudStyle.dim());
        g.setFont(HudStyle.labelFont());
        if (turret == null) {
            String text = "No tower selected";
            int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
            g.drawString(text, x, HudStyle.baseline(g, getHeight()));
            return;
        }
        Sprite.TOWER_BASE.drawInto((Graphics2D) g, 5, 4, 36, 36);
        turret.drawInto((Graphics2D) g, 5, 4, 36, 36);
        g.drawString(level, 47, 34);
        HudStyle.value(g);
        g.drawString(name, 47, 19);
        g.setFont(HudStyle.labelFont());
        for (int i = 0; i < details.length; i++) {
            g.drawString(details[i], 6, 54 + i * 15);
        }
    }
}
