/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Maintains fixed shop slots, sold cards and a continuing reroll stream.
 */
package towerdefense.climb.run;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import towerdefense.entity.tower.TowerType;

/** One visit to the camp with a persistent run-wide wallet. */
public final class Camp {
    private final CampOffer[] offers = new CampOffer[RunConfig.SLOTS];
    private final boolean[] sold = new boolean[RunConfig.SLOTS];
    private final RunInventory inventory;
    private final Random random;

    Camp(RunInventory inventory, Random random) {
        this.inventory = inventory;
        this.random = random;
        deal();
    }

    private void deal() {
        List<Relic> pool = OfferDeck.eligible(inventory.relics(), inventory.unlocked());
        List<TowerType> missing = OfferDeck.missing(inventory.unlocked());
        for (int slot = 0; slot < offers.length; slot++) {
            if (sold[slot]) continue;
            if (slot == 0 && !missing.isEmpty() && random.nextInt(2) == 0) {
                offers[slot] = new CampOffer(OfferDeck.take(missing, random));
            } else {
                Optional<Relic> relic = OfferDeck.ordinary(pool, random);
                offers[slot] = relic.map(CampOffer::new).orElse(null);
                relic.ifPresent(pool::remove);
            }
        }
    }

    /** Returns the card on this zero-based slot, including a sold card. */
    public Optional<CampOffer> getOffer(int slot) { return Optional.ofNullable(offers[slot]); }

    /** Reports whether a card was purchased during this visit. */
    public boolean isSold(int slot) { return sold[slot]; }

    /** Reports whether the slot holds an affordable, available item. */
    public boolean canBuy(int slot) {
        return !sold[slot] && offers[slot] != null && inventory.shards() >= offers[slot].getPrice();
    }

    /** Returns the current run-wide Mend price. */
    public int getMendPrice() { return inventory.mendPrice(); }

    /** Reports whether the current wallet covers Mend. */
    public boolean canMend() { return inventory.shards() >= getMendPrice(); }

    /** Reports whether a redraw can change the unsold offers and the wallet covers it. */
    public boolean canReroll() {
        if (inventory.shards() < RunConfig.REROLL_PRICE) return false;
        if (!sold[0] && !OfferDeck.missing(inventory.unlocked()).isEmpty()) return true;
        List<Relic> pool = OfferDeck.eligible(inventory.relics(), inventory.unlocked());
        pool.removeIf(relic -> relic.getRarity() == Rarity.BOSS);
        for (int slot = 0; slot < offers.length; slot++) {
            if (sold[slot]) continue;
            if (pool.size() > 1) return true;
            if (pool.isEmpty()) {
                if (offers[slot] != null) return true;
            } else if (offers[slot] == null || offers[slot].getRelic() != pool.remove(0)) {
                return true;
            }
        }
        return false;
    }

    void buy(int slot) {
        if (canBuy(slot)) {
            inventory.credit(-offers[slot].getPrice());
            offers[slot].grant(inventory);
            sold[slot] = true;
        }
    }

    void mend() {
        if (canMend()) inventory.mend();
    }

    void reroll() {
        if (canReroll()) {
            inventory.credit(-RunConfig.REROLL_PRICE);
            deal();
        }
    }
}
