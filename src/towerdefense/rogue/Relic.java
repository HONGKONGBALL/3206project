/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Holds a relic card and its run effects.
 */
package towerdefense.rogue;

import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;

/** A collectible rule modifier that can also affect a run between battles. */
public abstract class Relic extends Modifier implements Choice {
    private final String title;
    private final String description;
    private final Sprite icon;

    /** Sets the title, description and icon of the relic. */
    protected Relic(String title, String description, Sprite icon) {
        this.title = title;
        this.description = description;
        this.icon = icon;
    }

    /** Returns the card title. */
    @Override
    public String getTitle() {
        return title;
    }

    /** Returns the card description. */
    @Override
    public String getDescription() {
        return description;
    }

    /** Returns the card icon. */
    @Override
    public Sprite getIcon() {
        return icon;
    }

    /** Returns the gold available at the start of a floor. */
    public int startingGold(int gold) {
        return gold;
    }

    /** Applies the immediate effect of picking this relic. */
    public void onAcquire(RunState run) {
    }
}
