/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Records and replays the seed-zero camp purchase and reroll.
 */
package towerdefense.climb.run;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import towerdefense.entity.tower.TowerType;

/** Fixed inventory and production camp draw with the seed-zero floor-one stream. */
public final class CampRerollCheck {
    private CampRerollCheck() { }

    /** Publishes three snapshots of every slot, the two charges and each wallet balance. */
    public static void main(String[] args) throws Exception {
        List<String> original = run();
        if (!original.equals(run())) throw new AssertionError("Camp replay differs.");
        try (PrintWriter out = new PrintWriter(new File(args[0]), StandardCharsets.UTF_8)) {
            out.println("step\tcharge\twallet\tslot\toffer\tstatus\tprice");
            original.forEach(out::println);
        }
    }

    private static List<String> run() {
        RunInventory inventory = new RunInventory(Difficulty.KNIGHT);
        inventory.credit(17);
        Camp shop = new Camp(inventory, RunConfig.Stream.CAMP.draw(0, 1, 0));
        List<String> rows = new ArrayList<>();
        CampOffer card = shop.getOffer(0).orElseThrow();
        if (card.getBlueprint() != TowerType.BOMBARD || !shop.canBuy(0)
                || shop.getOffer(1).orElseThrow().getRelic() != Relic.BARBED_BOLTS
                || shop.getOffer(2).orElseThrow().getRelic() != Relic.GLASS_SPIRE) throw new AssertionError("Initial blueprint offer.");
        snapshot(rows, shop, inventory, "open", 0);
        shop.buy(0);
        if (!inventory.unlocked().contains(card.getBlueprint()) || inventory.shards() != 3) throw new AssertionError("Purchase.");
        snapshot(rows, shop, inventory, "buy-1", 14);
        if (!shop.canReroll()) throw new AssertionError("Reroll unavailable.");
        shop.reroll();
        if (shop.getOffer(0).orElseThrow() != card || !shop.isSold(0) || inventory.shards() != 0
                || shop.getOffer(1).orElseThrow().getRelic() != Relic.CHAIN_REACTION
                || shop.getOffer(2).orElseThrow().getRelic() != Relic.QUARTERMASTER)
            throw new AssertionError("Reroll settlement.");
        snapshot(rows, shop, inventory, "reroll", 3);
        return rows;
    }

    private static void snapshot(List<String> rows, Camp shop, RunInventory inventory, String step, int charge) {
        for (int i = 0; i < 3; i++) {
            CampOffer offer = shop.getOffer(i).orElseThrow();
            String item = offer.getBlueprint() == null ? offer.getRelic().name() : offer.getBlueprint().name();
            rows.add(step + "\t" + charge + "\t" + inventory.shards() + "\t" + (i + 1) + "\t"
                    + item + "\t" + (shop.isSold(i) ? "sold" : "available") + "\t" + offer.getPrice());
        }
    }
}
