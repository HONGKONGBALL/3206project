/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Describes the attacking payload shown in tower previews.
 */
package towerdefense.climb.tower;

import static towerdefense.climb.tower.ClimbTowerConfig.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.EnumMap;
import java.util.Locale;
import java.util.function.Function;
import towerdefense.entity.tower.TowerType;

/** English descriptions of each tower's intrinsic attack. */
final class WeaponDescription {
    private static final EnumMap<TowerType, Function<ClimbTower, String>> LABELS = new EnumMap<>(TowerType.class);
    static {
        LABELS.put(TowerType.BALLISTA, WeaponDescription::ballista);
        LABELS.put(TowerType.TESLA_COIL, WeaponDescription::coil);
        LABELS.put(TowerType.BOMBARD, WeaponDescription::bombard);
        LABELS.put(TowerType.VENOM_SPIRE, WeaponDescription::spire);
        LABELS.put(TowerType.RAILGUN, t -> RAIL_DAMAGE + " damage along a ray to the map edge");
        LABELS.put(TowerType.SIEGE_ENGINE, t -> blastLabel(SIEGE_DAMAGE, SIEGE_RADIUS));
        LABELS.put(TowerType.ARC_BLIGHT, t -> BLIGHT_DAMAGE + " damage, " + jumpLabel(BLIGHT_JUMPS, ARC_DECAY)
                + ", poison " + rateLabel(BLIGHT_POISON, DOSE_SECONDS));
        LABELS.put(TowerType.CRYO_MORTAR, t -> blastLabel(CRYO_DAMAGE, CRYO_RADIUS)
                + ", freeze " + durationLabel(CRYO_FREEZE, CRYO_BOSS_FREEZE));
    }

    private WeaponDescription() { }

    static String describe(ClimbTower tower) {
        return LABELS.get(tower.getType()).apply(tower);
    }

    private static String number(double value) {
        return new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }

    private static String ballista(ClimbTower tower) {
        int damage = bolt(tower.getLevel());
        if (tower.getMastery() == Mastery.SIEGE_BOLT) {
            return number(damage * SIEGE_BOLT_FACTOR) + " damage, unlimited pierce";
        }
        if (tower.getMastery() == Mastery.REPEATER) {
            return number(damage * REPEATER_FACTOR) + " damage, " + REPEATER_PIERCE + " pierce";
        }
        return damage + " damage, " + pierce(tower.getLevel()) + " pierce";
    }

    private static String coil(ClimbTower tower) {
        int damage = tesla(tower.getLevel());
        if (tower.getMastery() == Mastery.OVERLOAD) {
            return number(damage * OVERLOAD_FACTOR) + " damage, stun " + durationLabel(STUN, BOSS_STUN);
        }
        boolean storm = tower.getMastery() == Mastery.STORM_COIL;
        return damage + " damage, " + jumpLabel(storm ? STORM_JUMPS : jumps(tower.getLevel()), storm ? ARC_DECAY : TESLA_DECAY);
    }

    private static String bombard(ClimbTower tower) {
        int damage = mortar(tower.getLevel());
        double radius = blast(tower.getLevel());
        if (tower.getMastery() == Mastery.CLUSTER) {
            return "Centre and flanking blasts, each " + blastLabel(damage * CLUSTER_FACTOR, radius);
        }
        String label = blastLabel(damage, radius);
        return tower.getMastery() == Mastery.NAPALM ? label + ", fire " + rateLabel(FIRE_RATE, FIRE_SECONDS) : label;
    }

    private static String spire(ClimbTower tower) {
        int damage = venom(tower.getLevel());
        if (tower.getMastery() == Mastery.CORROSION) {
            return "Poison " + rateLabel(damage * CORROSION_FACTOR, DOSE_SECONDS) + " with Corrosion";
        }
        String label = "Poison " + rateLabel(damage, DOSE_SECONDS);
        return tower.getMastery() == Mastery.PLAGUE ? label + ", spreads on death" : label;
    }

    private static String blastLabel(double damage, double radius) {
        return number(damage) + " damage in radius " + number(radius);
    }

    private static String jumpLabel(int count, double decay) {
        return count + " jumps at " + number(100 * decay) + "%";
    }

    private static String durationLabel(double normal, double boss) {
        return number(normal) + " s (bosses " + number(boss) + " s)";
    }

    private static String rateLabel(double rate, double seconds) {
        return number(rate) + "/s for " + number(seconds) + " s";
    }
}
