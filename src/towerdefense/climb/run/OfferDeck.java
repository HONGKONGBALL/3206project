/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws distinct spoils and blueprints from the eligible pools.
 */
package towerdefense.climb.run;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import towerdefense.entity.tower.TowerType;

/** Weighted shop and reward draws in catalogue order. */
public final class OfferDeck {
    private OfferDeck() { }

    static List<Relic> eligible(List<Relic> owned, List<TowerType> unlocked) {
        List<Relic> pool = new ArrayList<>();
        for (Relic relic : Relic.values()) {
            if (!owned.contains(relic) && (relic.getRequiredTower() == null || unlocked.contains(relic.getRequiredTower()))) {
                pool.add(relic);
            }
        }
        return pool;
    }

    static List<TowerType> missing(List<TowerType> unlocked) {
        List<TowerType> result = new ArrayList<>(RunConfig.BLUEPRINTS);
        result.removeAll(unlocked);
        return result;
    }

    static <T> T take(List<T> pool, Random random) {
        return pool.remove(random.nextInt(pool.size()));
    }

    private static List<Relic> ofRarity(List<Relic> pool, Rarity rarity) {
        return pool.stream().filter(r -> r.getRarity() == rarity).toList();
    }

    static Optional<Relic> ordinary(List<Relic> pool, Random random) {
        List<Rarity> bands = new ArrayList<>();
        int total = 0;
        for (Rarity rarity : Rarity.values()) {
            if (rarity != Rarity.BOSS && !ofRarity(pool, rarity).isEmpty()) {
                bands.add(rarity);
                total += RunConfig.weight(rarity);
            }
        }
        if (bands.isEmpty()) return Optional.empty();
        int draw = random.nextInt(total);
        for (Rarity rarity : bands) {
            draw -= RunConfig.weight(rarity);
            if (draw < 0) {
                List<Relic> candidates = ofRarity(pool, rarity);
                return Optional.of(candidates.get(random.nextInt(candidates.size())));
            }
        }
        throw new AssertionError(draw);
    }

    /** Draws the free relic choices for an ordinary clearance or a boss kill. */
    public static List<Relic> spoils(List<Relic> owned, List<TowerType> unlocked, boolean bossKill, Random random) {
        List<Relic> pool = eligible(owned, unlocked);
        List<Relic> cards = new ArrayList<>();
        if (bossKill) {
            List<Relic> reserved = ofRarity(pool, Rarity.BOSS);
            if (reserved.isEmpty()) reserved = ofRarity(pool, Rarity.RARE);
            if (!reserved.isEmpty()) cards.add(reserved.get(random.nextInt(reserved.size())));
        }
        pool.removeAll(cards);
        while (cards.size() < RunConfig.SLOTS) {
            Optional<Relic> next = ordinary(pool, random);
            if (next.isEmpty()) break;
            cards.add(next.get());
            pool.remove(next.get());
        }
        return List.copyOf(cards);
    }

    static List<TowerType> blueprints(List<TowerType> unlocked, int count, Random random) {
        List<TowerType> pool = missing(unlocked);
        List<TowerType> offers = new ArrayList<>();
        while (!pool.isEmpty() && offers.size() < count) offers.add(take(pool, random));
        return List.copyOf(offers);
    }
}
