/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Deals distinct destinations and describes their effective battle rules.
 */
package towerdefense.climb.run;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;

/** A destination card with the same rules used to create its battle. */
public final class Door {
    private final String mapName;
    private final Omen omen;
    private final Modifier rules;
    private final int gold;

    private Door(String mapName, Omen omen, int floor, Modifier runRules) {
        this.mapName = mapName;
        this.omen = omen;
        rules = new ModifierSet(List.of(runRules, omen.modifier()));
        int base = ClimbConfig.BASE_GOLD + (floor - 1) * ClimbConfig.FLOOR_GOLD;
        gold = omen == Omen.LEAN_COFFERS ? base * ClimbConfig.LEAN_PERCENT / ClimbConfig.FULL_PERCENT : base;
    }

    /** Deals the ordinary three doors before drawing Cartographer's extra destination. */
    public static List<Door> deal(int floor, Modifier rules, Random random) {
        int count = RunConfig.DOORS;
        List<Omen> pool = new ArrayList<>(Arrays.asList(Omen.values()));
        List<Omen> omens = new ArrayList<>();
        pool.remove(Omen.CALM);
        omens.add(Omen.CALM);
        while (omens.size() < count) omens.add(pool.remove(random.nextInt(pool.size())));
        List<String> maps = RunConfig.maps(floor);
        List<String> drawn = new ArrayList<>();
        do {
            drawn.clear();
            for (int slot = 0; slot < count; slot++) drawn.add(maps.get(random.nextInt(maps.size())));
        } while (!drawn.containsAll(maps));
        List<Door> doors = new ArrayList<>();
        for (int slot = 0; slot < count; slot++) doors.add(new Door(drawn.get(slot), omens.get(slot), floor, rules));
        if (rules.doorCount(count) > count) {
            Omen omen = pool.remove(random.nextInt(pool.size()));
            String map = maps.get(random.nextInt(maps.size()));
            doors.add(new Door(map, omen, floor, rules));
        }
        return List.copyOf(doors);
    }

    /** Returns the map name printed on the card. */
    public String getMapName() { return mapName; }

    /** Returns the selected floor omen. */
    public Omen getOmen() { return omen; }

    /** Describes the starting wallet, enemy factors and guaranteed and conditional awards. */
    public String getDescription() {
        return gold + " gold · HP " + percent(rules.enemyHp(1)) + " · Shield " + percent(rules.enemyHp(1))
                + " · Speed " + percent(rules.enemySpeed(1))
                + " · +" + omen.getBonus() + " shards. " + omen.getDescription();
    }

    /** Returns two lines of effective battle quantities for the door preview. */
    public String getBattleStats() {
        String health = percent(rules.enemyHp(1));
        return gold + " gold · Speed " + percent(rules.enemySpeed(1))
                + "\nHP " + health + " · Shield " + health;
    }

    private String percent(double factor) {
        return BigDecimal.valueOf(factor).movePointRight(2).setScale(3, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString() + "%";
    }

    String fileName() { return mapName.toLowerCase(Locale.ROOT).replace(' ', '_') + ".txt"; }
    Modifier rules() { return rules; }
}
