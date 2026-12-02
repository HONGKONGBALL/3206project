/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores one tower in a build-phase snapshot.
 */
package towerdefense.io;

import java.io.Serializable;

/** The plain values needed to rebuild a tower. */
public final class SavedTower implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String type;
    private final int col;
    private final int row;
    private final int level;
    private final String targeting;
    private final int invested;
    private final double cooldown;

    /** Creates the value from its stored fields. */
    public SavedTower(String type, int col, int row, int level,
                     String targeting, int invested, double cooldown) {
        this.type = type;
        this.col = col;
        this.row = row;
        this.level = level;
        this.targeting = targeting;
        this.invested = invested;
        this.cooldown = cooldown;
    }

    /** Returns the saved type. */
    public String getType() {
        return type;
    }

    /** Returns the saved column. */
    public int getCol() {
        return col;
    }

    /** Returns the saved row. */
    public int getRow() {
        return row;
    }

    /** Returns the saved level. */
    public int getLevel() {
        return level;
    }

    /** Returns the saved targeting. */
    public String getTargeting() {
        return targeting;
    }

    /** Returns the saved gold investment. */
    public int getInvested() {
        return invested;
    }

    /** Returns the saved time until the next attack. */
    public double getCooldown() {
        return cooldown;
    }
}
