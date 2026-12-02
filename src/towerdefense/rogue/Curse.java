/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the handicap attached to a floor's door.
 */
package towerdefense.rogue;

import java.util.ArrayList;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;

/** Adjusts enemy strength, wave size and starting gold for one floor. */
public final class Curse extends Modifier {
    public static final Curse NONE = new Curse("Quiet road", "No curse on this floor.",
            Sprite.DOOR_QUIET, 100, 100, 100, 100);
    public static final Curse SWIFT = new Curse("Swift foes", "Enemies move 25% faster.",
            Sprite.DOOR_SWIFT, 100, 125, 100, 100);
    public static final Curse TOUGH = new Curse("Thick hides", "Enemies have 35% more health.",
            Sprite.DOOR_TOUGH, 135, 100, 100, 100);
    public static final Curse HORDE = new Curse("Horde", "40% more enemies.",
            Sprite.DOOR_HORDE, 100, 100, 140, 100);
    public static final Curse POOR = new Curse("Empty coffers", "Start with 30% less gold.",
            Sprite.DOOR_POOR, 100, 100, 100, 70);

    private final String title;
    private final String description;
    private final Sprite icon;
    private final int hpPercent;
    private final int speedPercent;
    private final int countPercent;
    private final int goldPercent;

    private Curse(String title, String description, Sprite icon, int hpPercent, int speedPercent,
                  int countPercent, int goldPercent) {
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.hpPercent = hpPercent;
        this.speedPercent = speedPercent;
        this.countPercent = countPercent;
        this.goldPercent = goldPercent;
    }

    /** Returns the curse title. */
    public String getTitle() {
        return title;
    }

    /** Returns the curse description. */
    public String getDescription() {
        return description;
    }

    /** Returns the door icon. */
    public Sprite getIcon() {
        return icon;
    }

    /** Returns the enemy health multiplier for this floor. */
    @Override
    public double enemyHp(double factor) {
        return factor * hpPercent / GameConfig.ROGUE_PERCENT;
    }

    /** Returns the enemy speed multiplier for this floor. */
    @Override
    public double enemySpeed(double factor) {
        return factor * speedPercent / GameConfig.ROGUE_PERCENT;
    }

    /** Returns the multiplier for this floor's wave budgets. */
    public double countFactor() {
        return (double) countPercent / GameConfig.ROGUE_PERCENT;
    }

    /** Returns the starting gold after applying the curse. */
    public int startingGold(int gold) {
        return gold * goldPercent / GameConfig.ROGUE_PERCENT;
    }

    /** Returns the hard door curses in their initial draw order. */
    public static List<Curse> hard() {
        return new ArrayList<>(List.of(SWIFT, TOUGH, HORDE, POOR));
    }
}
