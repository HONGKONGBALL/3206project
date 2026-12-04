/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Shows tower purchase quotes and mastery actions beside the selected site.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import java.util.function.Consumer;
import towerdefense.exception.GameException;
import towerdefense.climb.tower.Mastery;
import towerdefense.climb.run.CommandAction;
import towerdefense.core.GameConfig;
import towerdefense.core.TowerActions;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;

/** A compact action list with prices and the reason currently blocking each purchase. */
final class ClimbTowerMenu extends MapMenu<ClimbTowerMenu.Action> {
    private static final int WIDTH = ClimbMapLayout.towerWidth();
    private static final int HEIGHT = ClimbMapLayout.actionHeight();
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

    private Tower selected;
    private final World world;
    private final TowerActions shop;

    ClimbTowerMenu(World world) {
        this.world = world;
        this.shop = world.getTowerActions();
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

    List<Action> actions() {
        return getSelected().getLevel() == GameConfig.MAX_TOWER_LEVEL && !shop.masteryChoices(getSelected()).isEmpty()
                ? List.of(Action.UPGRADE, Action.MASTERY_A, Action.MASTERY_B, Action.FUSE, Action.TARGETING, Action.SELL)
                : List.of(Action.UPGRADE, Action.FUSE, Action.TARGETING, Action.SELL);
    }

    Mastery mastery(Action action) {
        return shop.masteryChoices(getSelected()).get(action == Action.MASTERY_A ? 0 : 1);
    }

    private Rectangle bounds(int row) {
        int tile = GameConfig.TILE_SIZE;
        int x = (getSelected().getCol() + 1) * tile;
        if (x + WIDTH > world.getMap().cols() * tile) x -= WIDTH + tile;
        int y = Math.min(getSelected().getRow() * tile, world.getMap().rows() * tile - actions().size() * HEIGHT);
        return new Rectangle(x, y + row * HEIGHT, WIDTH, HEIGHT);
    }

    @Override
    Action optionAt(Point pixel) {
        if (getSelected() == null || pixel == null) return null;
        List<Action> choices = actions();
        for (int i = 0; i < choices.size(); i++) {
            if (bounds(i).contains(pixel)) return choices.get(i);
        }
        return null;
    }

    String reason(Action action) {
        Tower tower = getSelected();
        if (action == Action.MASTERY_A || action == Action.MASTERY_B) {
            if (!actions().contains(action)) return "Choose a level 3 base tower.";
            return shop.masteryLockReason(tower, mastery(action));
        }
        if (action == Action.FUSE) {
            List<Tower> partners = shop.fusionPartners(tower);
            return partners.isEmpty() ? "Needs an adjacent level 3 recipe partner." : shop.fusionLockReason(tower, partners.get(0));
        }
        if (action == Action.UPGRADE && tower.isMaxLevel()) return "Final level reached.";
        if (action == Action.UPGRADE && tower.getUpgradeCost() > world.getPlayer().getGold()) return "More gold needed.";
        if (action == Action.TARGETING && !tower.hasTargetModes()) return "Automatic targeting.";
        return "";
    }

    void handle(Action action, FusionPicker fusion, BattleOrders orders, Consumer<String> message) throws GameException {
        String problem = reason(action);
        if (!problem.isEmpty()) {
            message.accept(problem);
            return;
        }
        if (action == Action.FUSE) {
            fusion.open(getSelected());
            close();
            return;
        }
        if (action == Action.MASTERY_A || action == Action.MASTERY_B) {
            Mastery choice = mastery(action);
            orders.send(CommandAction.MASTER, choice + " acquired.", getSelected().getCol(), getSelected().getRow(), choice.name());
            return;
        }
        Tower tower = getSelected();
        CommandAction command = action == Action.UPGRADE ? CommandAction.UPGRADE
                : action == Action.SELL ? CommandAction.SELL : CommandAction.TARGET;
        orders.send(command, text(action), tower.getCol(), tower.getRow());
        if (action == Action.SELL) close();
    }

    String description(Action action) {
        String problem = reason(action);
        if (!problem.isEmpty()) return problem;
        if (action == Action.MASTERY_A || action == Action.MASTERY_B) {
            return mastery(action) + " · " + ClimbMapOptions.effect(mastery(action));
        }
        if (action == Action.FUSE) return "Choose an adjacent partner to inspect the fusion.";
        if (action == Action.TARGETING) return "Cycle First, Last, Strongest and Nearest.";
        if (action == Action.SELL) return "Remove this tower and recover " + shop.getRefund(getSelected()) + " gold.";
        return "Advance to level " + (getSelected().getLevel() + 1) + " for " + getSelected().getUpgradeCost() + " gold.";
    }

    private String text(Action action) {
        if (action == Action.MASTERY_A || action == Action.MASTERY_B) {
            Mastery choice = mastery(action);
            return action.key + "   " + choice + " · " + shop.getMasteryCost(choice) + " gold";
        }
        if (action == Action.UPGRADE) return "U   Upgrade" + (getSelected().isMaxLevel() ? "" : " · " + getSelected().getUpgradeCost() + " gold");
        if (action == Action.FUSE) return "M   Fuse · " + shop.getFusionCost() + " gold";
        if (action == Action.SELL) return "S   Sell · +" + shop.getRefund(getSelected()) + " gold";
        return "T   Targeting · " + (getSelected().hasTargetModes() ? getSelected().getTargeting().getDisplayLabel()
                : getSelected().aimsAtTargets() ? "AUTO" : "ALL");
    }

    void draw(Graphics2D g, Point pointer) {
        if (getSelected() == null) return;
        drawRange(g, getSelected().getRange(), false);
        double minimum = getSelected().getType().stats().minimum();
        if (minimum > 0) drawRange(g, minimum, true);
        Action highlighted = displayed(pointer);
        List<Action> choices = actions();
        for (int i = 0; i < choices.size(); i++) {
            Action action = choices.get(i);
            Rectangle box = bounds(i);
            String reason = reason(action);
            g.setColor(new Color(32, 28, 23));
            g.fill(box);
            g.setColor(action == highlighted ? Color.YELLOW : HudStyle.dim());
            g.drawRect(box.x, box.y, box.width - 1, box.height - 1);
            g.setFont(HudStyle.labelFont());
            g.setColor(reason.isEmpty() ? HudStyle.light() : HudStyle.dim());
            g.drawString(text(action), box.x + 6, box.y + (reason.isEmpty() ? 20 : 13));
            if (!reason.isEmpty()) g.drawString(reason, box.x + 23, box.y + 26);
        }
    }
}
