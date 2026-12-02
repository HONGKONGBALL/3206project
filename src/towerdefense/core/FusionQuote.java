/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Captures a fusion's destination, price, result and parent specializations.
 */
package towerdefense.core;

import towerdefense.climb.tower.ClimbTower;
import towerdefense.entity.tower.TowerType;

/** The confirmation details for one selected tower and partner. */
public final class FusionQuote {
    private final TowerType resultType;
    private final boolean standard;
    private final int fee;
    private final int col;
    private final int row;
    private final String description;

    FusionQuote(ClimbTower selected, ClimbTower partner, int fee) {
        ClimbTower result = ClimbTower.fusionOf(selected, partner);
        resultType = result.getType();
        standard = result.isStandard();
        this.fee = fee;
        col = selected.getCol();
        row = selected.getRow();
        description = result.getDisplayName() + " at (" + col + ", " + row + ")"
                + " · " + fee + " gold · " + result.getStatsLine()
                + "\n" + parentDescription(selected) + "\n" + parentDescription(partner);
    }

    private String parentDescription(ClimbTower parent) {
        String outcome = standard && parent.getType() == resultType ? "carried" : "consumed";
        String mastery = parent.getMastery() == null ? "" : ", " + parent.getMastery();
        return parent.getDisplayName() + " level " + parent.getLevel() + mastery + " (" + outcome + ")";
    }

    /** Returns the hybrid type, or the retained carrier type for a Standard. */
    public TowerType getResultType() { return resultType; }

    /** Returns whether the result carries a banner. */
    public boolean isStandard() { return standard; }

    /** Returns the fee after the current discount. */
    public int getFee() { return fee; }

    /** Returns the destination column. */
    public int getCol() { return col; }

    /** Returns the destination row. */
    public int getRow() { return row; }

    /** Returns the result statistics and both parents' carried or consumed masteries. */
    public String getDescription() { return description; }
}
