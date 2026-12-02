/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shows actions and range previews beside a selected tower.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import towerdefense.entity.tower.Tower;

/** Actions and range previews for the selected tower. */
final class TowerMenu extends MapMenu<TowerMenu.Action> {
    enum Action {
        UPGRADE("U"), TARGETING("T"), SELL("S");

        private final String key;

        static Action fromKey(int keyCode) {
            for (Action action : values()) {
                if (action.key.charAt(0) == keyCode) {
                    return action;
                }
            }
            return null;
        }

        Action(String key) {
            this.key = key;
        }
    }

    private Tower selected;

    TowerMenu() {
        super(Action.values());
    }

    void select(Tower tower) {
        selected = tower;
        open(new Point(tower.getCol(), tower.getRow()));
    }

    @Override
    void close() {
        super.close();
        selected = null;
    }

    Tower getSelected() {
        return selected;
    }

    @Override
    void drawRanges(Graphics2D g, Action hovered) {
        if (hovered == Action.UPGRADE && !selected.isMaxLevel()) {
            drawRange(g, selected.getNextRange(), true);
        }
        drawRange(g, selected.getRange(), false);
    }

    @Override
    boolean isLocked(Action action) {
        return (action == Action.UPGRADE && selected.isMaxLevel())
                || (action == Action.TARGETING && !selected.aimsAtTargets());
    }

    @Override
    int cost(Action action) {
        return action == Action.UPGRADE && !selected.isMaxLevel() ? selected.getUpgradeCost() : 0;
    }

    @Override
    String keyLabel(Action action) {
        return action.key;
    }

    @Override
    String caption(Action action) {
        if (action == Action.UPGRADE) {
            return selected.isMaxLevel() ? "MAX" : selected.getUpgradeCost() + "g";
        }
        if (action == Action.TARGETING) {
            return selected.aimsAtTargets() ? selected.getTargeting().getDisplayLabel() : "ALL";
        }
        return "+" + selected.getSellValue() + "g";
    }

    @Override
    void drawIcon(Graphics2D g, Action action) {
        if (action == Action.UPGRADE) {
            g.fillPolygon(new int[] {-8, 0, 8, 3, 3, -3, -3},
                    new int[] {-3, -12, -3, -3, 4, 4, -3}, 7);
        } else if (action == Action.TARGETING) {
            g.drawOval(-6, -11, 12, 12);
            g.drawLine(-9, -5, 9, -5);
            g.drawLine(0, -14, 0, 4);
        } else {
            g.setColor(new Color(246, 201, 87));
            g.fillOval(-7, -12, 14, 14);
            g.setColor(new Color(142, 90, 25));
            g.drawOval(-5, -10, 10, 10);
        }
    }
}
