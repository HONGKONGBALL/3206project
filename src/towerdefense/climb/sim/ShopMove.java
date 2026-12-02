/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Describes a legal quoted tower purchase and resolves frozen policy tie breaks.
 */
package towerdefense.climb.sim;

import towerdefense.climb.run.CommandAction;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.tower.TowerType;

final class ShopMove {
    private final CommandAction action;
    private final TowerType type;
    private final Mastery mastery;
    private final boolean standard;
    private final int site;
    private final int partner;
    private final int cost;
    private final double gain;
    private final int level;

    ShopMove(CommandAction action, TowerType type, Mastery mastery, boolean standard,
             int site, int partner, int cost, double gain) {
        this(action, type, mastery, standard, site, partner, cost, gain, 0);
    }

    ShopMove(CommandAction action, TowerType type, Mastery mastery, boolean standard,
             int site, int partner, int cost, double gain, int level) {
        this.level = level;
        this.action = action;
        this.type = type;
        this.mastery = mastery;
        this.standard = standard;
        this.site = site;
        this.partner = partner;
        this.cost = cost;
        this.gain = gain;
    }

    String option() {
        if (action == CommandAction.UPGRADE) return "";
        if (mastery != null) return mastery.name();
        return standard ? "STANDARD_" + type.name() : type.name();
    }

    String holdKey() {
        return action == CommandAction.UPGRADE ? "UPGRADE_" + type.name() + "_" + level : option();
    }

    void count(java.util.Set<String> options) {
        if (standard) options.add("STANDARD");
        if (action != CommandAction.UPGRADE) options.add(option());
    }

    boolean build() { return action == CommandAction.BUILD; }
    TowerType type() { return type; }
    int site() { return site; }
    boolean changesSite(int place) { return site == place || partner == place; }
    int price() { return cost; }
    boolean productive() { return gain > 0; }

    private int rank() {
        if (standard) return Integer.MAX_VALUE;
        return mastery == null ? type.ordinal() : mastery.ordinal();
    }

    boolean beats(ShopMove other) {
        if (other == null) return true;
        if (cost == 0 && gain > 0 && other.cost > 0) return true;
        if (other.cost == 0 && other.gain > 0 && cost > 0) return false;
        double left = gain * Math.max(1, other.cost);
        double right = other.gain * Math.max(1, cost);
        if (left != right) return left > right;
        if (action != other.action) return action.ordinal() < other.action.ordinal();
        if (rank() != other.rank()) return rank() < other.rank();
        if (site != other.site) return site < other.site;
        return partner < other.partner;
    }

    void apply(ShopPolicy.Input input) {
        String x = Integer.toString(site % RoadFootprints.COLS);
        String y = Integer.toString(site / RoadFootprints.COLS);
        if (build()) input.apply(action, type.name(), x, y);
        else if (action == CommandAction.MASTER) input.apply(action, x, y, mastery.name());
        else if (action == CommandAction.FUSE) {
            input.apply(action, x, y, Integer.toString(partner % RoadFootprints.COLS),
                    Integer.toString(partner / RoadFootprints.COLS));
        } else input.apply(action, x, y);
    }

    String identity() {
        String pair = partner < 0 ? "" : " partner=" + partner % RoadFootprints.COLS + "," + partner / RoadFootprints.COLS;
        return action.name() + " " + holdKey() + " at=" + site % RoadFootprints.COLS + "," + site / RoadFootprints.COLS
                + pair;
    }
    String description() { return identity() + " gold=" + cost; }
}
