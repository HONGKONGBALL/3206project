/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Constructs towers with the rules for the current game.
 */
package towerdefense.entity.tower;

import towerdefense.core.Modifier;

/** Constructs a tower at a tile with the supplied rules. */
@FunctionalInterface
public interface TowerFactory {
    /** Creates a tower at the given column and row. */
    Tower create(int col, int row, Modifier modifier);
}
