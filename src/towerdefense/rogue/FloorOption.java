/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Pairs a map and its curse with a floor-clear reward.
 */
package towerdefense.rogue;

import towerdefense.entity.Sprite;

/** A door leading to a battle on the named map. */
public final class FloorOption implements Choice {
    private final String mapName;
    private final Curse curse;
    private final int bonusLives;

    /** Creates a door with its map, curse and life reward. */
    public FloorOption(String mapName, Curse curse, int bonusLives) {
        this.mapName = mapName;
        this.curse = curse;
        this.bonusLives = bonusLives;
    }

    /** Returns the destination map name. */
    public String getMapName() {
        return mapName;
    }

    /** Returns the curse applied to the floor. */
    public Curse getCurse() {
        return curse;
    }

    /** Returns the lives awarded for clearing the floor. */
    public int getBonusLives() {
        return bonusLives;
    }

    /** Returns the title of the door's curse. */
    @Override
    public String getTitle() {
        return curse.getTitle();
    }

    /** Describes the curse and the reward for clearing the floor. */
    @Override
    public String getDescription() {
        if (bonusLives > 0) {
            return curse.getDescription() + " Clear it for +" + bonusLives + " lives.";
        }
        return curse.getDescription();
    }

    /** Returns the door icon for this curse. */
    @Override
    public Sprite getIcon() {
        return curse.getIcon();
    }
}
