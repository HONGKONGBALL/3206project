/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements tower and craft relic rules.
 */
package towerdefense.climb.run;

import static towerdefense.climb.run.RelicConfig.*;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.climb.tower.ClimbTower;

/** Rule implementations for tower and craft relic cards. */
final class CraftRelics {
    private CraftRelics() { }

    static final class BarbedBolts extends Modifier {
        /** Limited Ballista bolts pierce one more enemy. */
        @Override
        public int boltPierce(int amount) {
            return amount + 1;
        }
    }

    static final class Conductor extends Modifier {
        /** Chain lightning gains one additional jump. */
        @Override
        public int lightningJumps(int amount) {
            return amount + 1;
        }
    }

    static final class WideBeacon extends Modifier {
        /** Extends the Chill footprint of Beacons, Standards and Frostbite Spires. */
        @Override
        public double auraRadius(TowerType type, double radius) {
            return type == TowerType.CHILL_BEACON || type == TowerType.FROSTBITE_SPIRE ? radius + BEACON_RANGE : radius;
        }
    }

    static final class HeavyPowder extends Modifier {
        /** Blast radius increases by 0.4 tile. */
        @Override
        public double blastRadius(double amount) {
            return amount + BLAST_RANGE;
        }
    }

    static final class LingeringVenom extends Modifier {
        /** Poison doses last 50% longer. */
        @Override
        public double poisonDuration(double amount) {
            return amount * POISON_TIME;
        }
    }

    static final class GildedBanner extends Modifier {
        /** Projected banners give 10 extra percentage points of speed. */
        @Override
        public double bannerBonus(double amount) {
            return add(amount, BANNER_SPEED);
        }
    }

    static final class Apprentice extends Modifier {
        /** Pay half the mastery fee, rounded down. */
        @Override
        public int masteryCost(int amount) {
            return amount / DOUBLE;
        }
    }

    static final class MasterSmith extends Modifier {
        /** Waives the fusion fee. */
        @Override
        public int fusionCost(int cost) {
            return 0;
        }

        /** Adds hybrid attack speed, including a Standard carrier. */
        @Override
        public double attackSpeedBonus(Tower source, World world, double bonus) {
            return source instanceof ClimbTower && ((ClimbTower) source).isHybrid() ? add(bonus, HYBRID_SPEED) : bonus;
        }
    }
}
