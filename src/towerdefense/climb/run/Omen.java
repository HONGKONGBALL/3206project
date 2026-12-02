/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Lists door omens, their battle effects and shard bonuses.
 */
package towerdefense.climb.run;

import static towerdefense.climb.run.RelicConfig.*;
import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** The seven omens in door draw order. */
public enum Omen {
    CALM("Calm", "Ordinary floor conditions.", 0, 1, Sprite.DOOR_QUIET, Modifier.NONE),
    SWIFT("Swift", "Enemy speed +25%.", SWIFT_SHARDS, 1, Sprite.DOOR_SWIFT, new SpawnModifier(1, SWIFT_SPEED)),
    THICK_HIDES("Thick Hides", "Enemy HP and shields ×1.35.", THICK_SHARDS, 1, Sprite.DOOR_TOUGH, new SpawnModifier(THICK_HP, 1)),
    HORDE("Horde", "Wave budgets ×1.4.", HORDE_SHARDS, HORDE_BUDGET, Sprite.DOOR_HORDE, Modifier.NONE),
    LEAN_COFFERS("Lean Coffers", "Starting gold −30%.", LEAN_SHARDS, 1, Sprite.DOOR_POOR, Modifier.NONE),
    FOG("Fog", "Tower range and aura radius ×0.85.", FOG_SHARDS, 1, Sprite.DOOR_FOG, new Fog()),
    CHAMPIONS("Champions", "One Champion per wave has ×4 HP. Each pays +1 shard, up to +3 per floor.",
            CHAMPION_SHARDS, 1, Sprite.DOOR_CHAMPIONS, Modifier.NONE);

    private final String title;
    private final String description;
    private final int bonus;
    private final double budget;
    private final Sprite icon;
    private final Modifier modifier;

    Omen(String title, String description, int bonus, double budget, Sprite icon, Modifier modifier) {
        this.title = title;
        this.description = description;
        this.bonus = bonus;
        this.budget = budget;
        this.icon = icon;
        this.modifier = modifier;
    }

    /** Returns the printed omen name. */
    public String getTitle() { return title; }

    /** Returns the affected quantity shown on a door. */
    public String getDescription() { return description; }

    /** Returns the guaranteed shard award. */
    public int getBonus() { return bonus; }

    /** Returns the soft-budget multiplier. */
    public double getBudgetFactor() { return budget; }

    /** Returns the icon for this door. */
    public Sprite getIcon() { return icon; }

    /** Supplies the omen's in-combat rules. */
    public Modifier modifier() { return modifier; }

    private static final class Fog extends Modifier {
        /** Scales targeting range after bonuses. */
        @Override
        public double towerRange(TowerType type, double range) { return range * FOG_RANGE; }

        /** Scales projected radii after bonuses. */
        @Override
        public double auraRadius(TowerType type, double radius) { return radius * FOG_RANGE; }
    }
}
