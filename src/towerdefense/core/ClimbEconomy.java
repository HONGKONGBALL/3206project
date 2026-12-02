/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Tracks actual spending and countdown eligibility on each climb tower.
 */
package towerdefense.core;

import static towerdefense.climb.ClimbConfig.*;
import java.util.HashMap;
import java.util.Map;
import towerdefense.entity.tower.Tower;

/** The prices, countdown bonuses and receipts for one floor. */
final class ClimbEconomy {
    private final Map<Tower, Receipt> receipts = new HashMap<>();
    private boolean firstBuild = true;

    static int startingGold(int floor, boolean lean) {
        int normal = BASE_GOLD + FLOOR_GOLD * (floor - 1);
        return lean ? normal * LEAN_PERCENT / FULL_PERCENT : normal;
    }

    int buildCost(Modifier modifier, int price) {
        return firstBuild ? modifier.firstBuildCost(price) : price;
    }

    void built(Tower tower, int amount, int countdown) {
        receipts.put(tower, new Receipt(amount, countdown));
        firstBuild = false;
    }

    void paid(Tower tower, int amount, int countdown) {
        Receipt receipt = receipts.get(tower);
        receipt.paid += amount;
        if (receipt.countdown != countdown) {
            receipt.countdown = -1;
        }
    }

    void fused(Tower selected, Tower partner, Tower result, int fee, int countdown) {
        Receipt a = receipts.remove(selected);
        Receipt b = receipts.remove(partner);
        int origin = a.countdown == countdown && b.countdown == countdown ? countdown : -1;
        receipts.put(result, new Receipt(a.paid + b.paid + fee, origin));
    }

    int paid(Tower tower) {
        return receipts.get(tower).paid;
    }

    int refund(Tower tower, Modifier modifier, int countdown) {
        Receipt receipt = receipts.get(tower);
        int rate = countdown >= 0 && receipt.countdown == countdown
                ? FULL_PERCENT : modifier.sellPercent(REFUND_PERCENT);
        return receipt.paid * Math.max(0, Math.min(FULL_PERCENT, rate)) / FULL_PERCENT;
    }

    void sold(Tower tower) {
        receipts.remove(tower);
    }

    void reset() {
        firstBuild = true;
        receipts.clear();
    }

    private static final class Receipt {
        private int paid;
        private int countdown;

        Receipt(int paid, int countdown) {
            this.paid = paid;
            this.countdown = countdown;
        }
    }
}
