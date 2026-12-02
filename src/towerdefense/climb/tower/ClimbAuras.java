/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Evaluates neighbouring banners and enemy auras on the current board.
 */
package towerdefense.climb.tower;

import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

/** The projection and damage phases of climb tower auras. */
public final class ClimbAuras {
    private ClimbAuras() { }

    /** Recomputes support bonuses first, then projects active beacons. */
    public static void evaluate(World world) {
        for (Tower tower : world.getTowers()) {
            if (tower instanceof ClimbTower) refreshBanner(world, (ClimbTower) tower);
        }
        for (Tower tower : world.getTowers()) {
            if (!(tower instanceof ClimbTower) || !tower.canProjectAura()) continue;
            ClimbTower beacon = (ClimbTower) tower;
            if (!beacon.isChill()) continue;
            for (Enemy enemy : world.getEnemies()) {
                if (covers(beacon, enemy)) {
                    enemy.getStatus().projectSlow(slow(beacon), beacon.rules().auraSlowTicks(1));
                    enemy.getStatus().expose(beacon.rules().vulnerability(exposure(beacon)), GameConfig.STEP);
                }
            }
        }
    }

    private static double slow(ClimbTower beacon) {
        return beacon.rules().slowFactor(beacon.getType() == TowerType.FROSTBITE_SPIRE
                ? ClimbTowerConfig.FROSTBITE_SLOW : ClimbTowerConfig.chill(beacon.getLevel()));
    }

    private static double exposure(ClimbTower beacon) {
        if (beacon.getMastery() == Mastery.BRITTLE) return ClimbTowerConfig.BRITTLE_EXPOSURE;
        return ClimbTowerConfig.exposure(beacon.getType() == TowerType.FROSTBITE_SPIRE
                ? GameConfig.MAX_TOWER_LEVEL : beacon.getLevel());
    }

    static void refreshBanner(World world, ClimbTower receiver) {
        double speed = receiver.isStandard() ? ClimbTowerConfig.banner(GameConfig.MAX_TOWER_LEVEL) : 0;
        double range = 0;
        for (Tower tower : world.getTowers()) {
            if (!(tower instanceof ClimbTower)) continue;
            ClimbTower banner = (ClimbTower) tower;
            if (!projectsTo(banner, receiver)) continue;
            speed = Math.max(speed, projectedSpeed(banner));
            if (banner.getMastery() == Mastery.WAR_DRUMS) range = ClimbTowerConfig.DRUMS_RANGE;
        }
        receiver.receiveBanner(world.getModifier().attackSpeedBonus(receiver, world, speed), range);
    }

    static double projectedSpeed(ClimbTower banner) {
        return banner.rules().bannerBonus(ClimbTowerConfig.banner(banner.getLevel()));
    }

    static double bannerRadius(ClimbTower banner) {
        return banner.rules().auraRadius(TowerType.WAR_BANNER, ClimbTowerConfig.WAR_BANNER.range(1));
    }

    private static boolean projectsTo(ClimbTower banner, Tower other) {
        int dx = banner.getCol() - other.getCol();
        int dy = banner.getRow() - other.getRow();
        return (banner.getType() == TowerType.WAR_BANNER || banner.isStandard()) && banner.canProjectAura()
                && (dx != 0 || dy != 0) && Math.abs(dx) <= 1 && Math.abs(dy) <= 1
                && Math.hypot(dx, dy) <= bannerRadius(banner);
    }

    /** Returns whether the credited source tile is covered by any active Tithe. */
    public static boolean tithe(World world, Tower source) {
        return titheOwner(world, source) != null;
    }

    /** Returns the oldest active Tithe covering this killer's tile. */
    public static ClimbTower titheOwner(World world, Tower source) {
        if (source == null) return null;
        ClimbTower earliest = null;
        for (Tower tower : world.getTowers()) {
            if (!(tower instanceof ClimbTower)) continue;
            ClimbTower banner = (ClimbTower) tower;
            if (banner.getMastery() == Mastery.TITHE && projectsTo(banner, source)
                    && (earliest == null || banner.getCreationId() < earliest.getCreationId())) earliest = banner;
        }
        return earliest;
    }

    private static boolean covers(ClimbTower tower, Enemy enemy) {
        return enemy.isTargetable() && Math.hypot(enemy.getX() - tower.getX(),
                enemy.getY() - tower.getY()) <= tower.getRange();
    }

    static void pulse(World world, ClimbTower source) {
        for (Enemy enemy : world.getEnemies()) {
            if (covers(source, enemy)) {
                double time = enemy.isBoss() ? ClimbTowerConfig.PULSE_BOSS_FREEZE : ClimbTowerConfig.PULSE_FREEZE;
                enemy.freeze(world.getModifier().controlDuration(time));
            }
        }
    }

    /** Applies each active Frostbite aura to this victim in tower placement order. */
    public static void damage(World world, Enemy enemy) {
        for (Tower tower : world.getTowers()) {
            if (tower.getType() == TowerType.FROSTBITE_SPIRE && tower.canProjectAura()
                    && covers((ClimbTower) tower, enemy)) {
                double rate = world.getModifier().towerDamage(tower.getType(), ClimbTowerConfig.FROSTBITE_RATE);
                rate = world.getModifier().outgoingDamage(tower, world, rate);
                world.strike(enemy, rate * GameConfig.STEP, DamageKind.BYPASS_ARMOR, tower);
            }
        }
    }

    static String describe(ClimbTower tower) {
        if (tower.getType() == TowerType.WAR_BANNER) {
            return "+" + Math.round(projectedSpeed(tower) * 100) + "% speed"
                    + (tower.getMastery() == Mastery.WAR_DRUMS ? " · +0.5 range" : "")
                    + (tower.getMastery() == Mastery.TITHE ? " · +1 gold/kill" : "");
        }
        return Math.round(slow(tower) * 100) + "% movement · +" + Math.round(exposure(tower) * 100) + "% damage"
                + (tower.getType() == TowerType.FROSTBITE_SPIRE ? " · " + ClimbTowerConfig.FROSTBITE_RATE + " damage/s" : "");
    }
}
