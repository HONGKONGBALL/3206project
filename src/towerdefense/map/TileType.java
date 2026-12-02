/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Describes each tile's file character, traversal rules and appearance.
 */
package towerdefense.map;

import java.awt.Color;

/** The five tile types accepted by the map file. */
public enum TileType {
    GROUND('.', true, false, new Color(183, 207, 164), ""),
    PATH('#', false, true, new Color(224, 199, 156), ""),
    SPAWN('S', false, true, new Color(52, 111, 90), "S"),
    BASE('B', false, true, new Color(44, 78, 117), "B"),
    BLOCKED('X', false, false, new Color(103, 112, 118), "");

    private final char symbol;
    private final boolean buildable;
    private final boolean walkable;
    private final Color color;
    private final String label;

    TileType(char symbol, boolean buildable, boolean walkable, Color color, String label) {
        this.symbol = symbol;
        this.buildable = buildable;
        this.walkable = walkable;
        this.color = color;
        this.label = label;
    }

    /** Looks up a file character, returning null for an unknown character. */
    public static TileType fromSymbol(char symbol) {
        for (TileType tile : values()) {
            if (tile.symbol == symbol) {
                return tile;
            }
        }
        return null;
    }

    /** Returns whether a tower can be placed on this terrain. */
    public boolean isBuildable() {
        return buildable;
    }

    /** Returns whether this tile belongs to the walking route. */
    public boolean isWalkable() {
        return walkable;
    }

    /** Returns the tile's fill color. */
    public Color getColor() {
        return color;
    }

    /** Returns the tile's map label, or an empty string for plain terrain. */
    public String getLabel() {
        return label;
    }
}
