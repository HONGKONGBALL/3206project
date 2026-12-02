/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Describes a selectable card in a Tower Climb run.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;

/** Supplies the information displayed for a selectable card. */
public interface Choice {
    /** Returns the card title. */
    String getTitle();

    /** Returns the card description. */
    String getDescription();

    /** Returns the card icon. */
    Sprite getIcon();
}
