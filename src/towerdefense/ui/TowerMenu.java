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
import java.util.Optional;
import java.util.function.Consumer;
import towerdefense.exception.GameException;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

/** Actions and range previews for the selected tower. */
class TowerMenu extends MapMenu<TowerMenu.Action> {
    enum Action {
        UPGRADE("U"), TARGETING("T"), SELL("S"), FUSE("M"), MASTERY_A("Q"), MASTERY_B("E");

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

    private final World world;
    private Tower selected;

    TowerMenu(World world) {
        super(new Action[]{Action.UPGRADE, Action.TARGETING, Action.SELL, Action.FUSE});
        this.world = world;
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
        if (hovered == Action.FUSE) {
            Optional<Tower> partner = world.findFusionPartner(selected);
            if (partner.isPresent()) {
                drawRange(g, selected.getNextRange(), true);
                int size = GameConfig.TILE_SIZE;
                g.setColor(Color.YELLOW);
                g.drawRect(partner.get().getCol() * size + 1, partner.get().getRow() * size + 1, size - 2, size - 2);
            }
        }
        drawRange(g, selected.getRange(), false);
    }

    @Override
    boolean isLocked(Action action) {
        return (action == Action.FUSE && !world.findFusionPartner(selected).isPresent())
                || (action == Action.UPGRADE && selected.isMaxLevel())
                || (action == Action.TARGETING && !selected.hasTargetModes());
    }

    @Override
    int cost(Action action) {
        return action == Action.UPGRADE && !selected.isMaxLevel() ? selected.getUpgradeCost() : 0;
    }

    void handle(Action action, FusionPicker fusion, BattleOrders orders, Consumer<String> message)
            throws GameException {
        Tower tower = getSelected();
        String name = tower.getType().getDisplayName() + " tower";
        if (action == TowerMenu.Action.MASTERY_A || action == TowerMenu.Action.MASTERY_B) return;
        if (action == TowerMenu.Action.UPGRADE) {
            world.upgradeTower(tower);
            message.accept(name + " upgraded to level " + tower.getLevel() + ".");
        } else if (action == TowerMenu.Action.FUSE) {
            world.fuseTower(tower);
            message.accept(tower.getType().getDisplayName() + " towers fused into an Elite tower.");
        } else if (action == TowerMenu.Action.SELL) {
            int refund = world.sellTower(tower);
            close();
            message.accept(name + " sold for " + refund + " gold.");
        } else if (isLocked(action)) {
            message.accept(tower.getType() == TowerType.ICE ? "Ice towers affect every enemy in range."
                : "This tower uses automatic targeting.");
        } else {
            tower.cycleTargeting();
            message.accept("Targeting: " + tower.getTargeting().getDisplayLabel() + ".");
        }
    }

    @Override
    String keyLabel(Action action) {
        return action.key;
    }

    @Override
    String caption(Action action) {
        if (action == Action.FUSE) {
            if (selected.isElite()) {
                return "DONE";
            }
            if (!selected.isMaxLevel()) {
                return "LV 3";
            }
            return isLocked(action) ? "PAIR" : "Fuse";
        }
        if (action == Action.UPGRADE) {
            if (selected.isElite()) {
                return "ELITE";
            }
            return selected.isMaxLevel() ? "MAX" : selected.getUpgradeCost() + "g";
        }
        if (action == Action.TARGETING) {
            return selected.hasTargetModes() ? selected.getTargeting().getDisplayLabel()
                    : selected.aimsAtTargets() ? "AUTO" : "ALL";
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
        } else if (action == Action.FUSE) {
            g.drawLine(-7, 3, 0, -4);
            g.drawLine(7, 3, 0, -4);
            g.drawLine(0, -4, 0, -12);
            g.drawLine(0, -12, -3, -9);
            g.drawLine(0, -12, 3, -9);
        } else {
            g.setColor(new Color(246, 201, 87));
            g.fillOval(-7, -12, 14, 14);
            g.setColor(new Color(142, 90, 25));
            g.drawOval(-5, -10, 10, 10);
        }
    }
}
