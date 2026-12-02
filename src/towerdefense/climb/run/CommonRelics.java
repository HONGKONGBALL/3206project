/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements common relic rules.
 */
package towerdefense.climb.run;

import static towerdefense.climb.run.RelicConfig.*;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;

/** Rule implementations for common relic cards. */
final class CommonRelics {
    private CommonRelics() { }

    private static int neighbours(Tower source, World world) {
        int count = 0;
        for (Tower tower : world.getTowers()) {
            int dx = Math.abs(source.getCol() - tower.getCol());
            int dy = Math.abs(source.getRow() - tower.getRow());
            if ((dx != 0 || dy != 0) && dx <= 1 && dy <= 1) {
                count++;
            }
        }
        return count;
    }

    static final class Whetstone extends Modifier {
        /** Double the first tower hit on each enemy. */
        @Override
        public double firstHitDamage(double amount) {
            return amount * DOUBLE;
        }
    }

    static final class LoneWatch extends Modifier {
        /** Boosts damage from a tower with eight empty neighbouring sites. */
        @Override
        public double outgoingDamage(Tower source, World world, double amount) {
            return neighbours(source, world) == 0 ? amount * LONE_DAMAGE : amount;
        }
    }

    static final class TightRanks extends Modifier {
        /** Adds speed when at least two neighbours are occupied. */
        @Override
        public double attackSpeedBonus(Tower source, World world, double bonus) {
            return neighbours(source, world) >= MIN_NEIGHBOURS ? add(bonus, TIGHT_SPEED) : bonus;
        }
    }

    static final class Quartermaster extends Modifier {
        /** The first build on each floor is free. */
        @Override
        public int firstBuildCost(int amount) {
            return 0;
        }
    }

    static final class ScrapDealer extends Modifier {
        /** Refunds the full investment in a countdown sale. */
        @Override
        public int sellPercent(int amount) {
            return FULL_REFUND;
        }
    }

    static final class EarlyBird extends Modifier {
        /** Qualifying early calls pay double. */
        @Override
        public int earlyCallBonus(int amount) {
            return amount * DOUBLE;
        }
    }

    static final class FieldRations extends Modifier {
        /** Gain one life after each cleared floor. */
        @Override
        public int floorLives(int amount) {
            return amount + 1;
        }
    }

    static final class EmberPurse extends Modifier {
        /** Gain 30% more shards. */
        @Override
        public double shardFactor(double amount) {
            return amount * PURSE;
        }
    }
}
