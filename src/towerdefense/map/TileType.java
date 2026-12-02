/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Describes each tile's file character, traversal rules and appearance.
 */
package towerdefense.map;

import towerdefense.entity.Sprite;

/** The five tile types accepted by the map file. */
public enum TileType {
    GROUND('.', true, false, null),
    PATH('#', false, true, null),
    SPAWN('S', false, true, Sprite.SPAWN),
    BASE('B', false, true, Sprite.BASE),
    BLOCKED('X', false, false, null);

    private final char symbol;
    private final boolean buildable;
    private final boolean walkable;
    private final Sprite marker;

    TileType(char symbol, boolean buildable, boolean walkable, Sprite marker) {
        this.symbol = symbol;
        this.buildable = buildable;
        this.walkable = walkable;
        this.marker = marker;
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

    /** Returns the endpoint marker, or null for ordinary terrain. */
    public Sprite getMarker() {
        return marker;
    }
}
