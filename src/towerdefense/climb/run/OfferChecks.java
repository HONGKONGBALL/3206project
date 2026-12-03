/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks seeded door, reward and camp draws through their production dealers.
 */
package towerdefense.climb.run;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import towerdefense.entity.tower.TowerType;

/** Deterministic draw and transaction fixtures for ClimbSimulation. */
public final class OfferChecks {
    private OfferChecks() { }

    /** Runs 1,000 reproducible draws and the exhausted-pool and reroll fixtures. */
    public static void run() throws ReflectiveOperationException {
        doors();
        spoils();
        camp();
        exhausted();
    }

    private static void doors() {
        RunInventory fixture = new RunInventory(Difficulty.KNIGHT);
        for (int count = 3; count <= 4; count++) {
            if (count == 4) fixture.acquire(Relic.CARTOGRAPHER);
            List<Door> cards = Door.deal(2, fixture.rules(), RunConfig.Stream.DOORS.draw(0, 2, 0));
            assert cards.size() == count;
            assert cards.get(0).getMapName().equals("Old Crossroads") && cards.get(0).getOmen() == Omen.CALM;
            assert cards.get(1).getMapName().equals("Mill Stream") && cards.get(1).getOmen() == Omen.HORDE;
            assert cards.get(2).getMapName().equals("Mill Stream") && cards.get(2).getOmen() == Omen.CHAMPIONS;
            if (count == 4) assert cards.get(3).getMapName().equals("Mill Stream") && cards.get(3).getOmen() == Omen.SWIFT;
        }
        for (long seed = 0; seed < 1000; seed++) {
            RunInventory inventory = new RunInventory(Difficulty.KNIGHT);
            if (seed % 2 == 0) inventory.acquire(Relic.CARTOGRAPHER);
            for (int floor = 1; floor <= 10; floor++) {
                List<Door> cards = Door.deal(floor, inventory.rules(), RunConfig.Stream.DOORS.draw(seed, floor, 0));
                assert cards.size() == (seed % 2 == 0 ? 4 : 3);
                assert cards.get(0).getOmen() == Omen.CALM;
                assert cards.stream().map(Door::getOmen).distinct().count() == cards.size();
                assert cards.stream().limit(3).map(Door::getMapName).distinct().count() == (floor == 10 ? 1 : 2);
            }
        }
        System.out.println("C76 PASS");
    }

    private static void spoils() {
        for (int seed = 0; seed < 1000; seed++) {
            List<Relic> owned = List.of(Relic.EARLY_BIRD);
            List<TowerType> towers = RunConfig.STARTERS;
            boolean boss = seed % 2 == 0;
            List<Relic> cards = OfferDeck.spoils(owned, towers, boss, RunConfig.Stream.SPOILS.draw(seed, 3, 0));
            assert cards.size() == 3 && new HashSet<>(cards).size() == 3;
            assert !cards.contains(Relic.EARLY_BIRD);
            assert (cards.get(0).getRarity() == Rarity.BOSS) == boss;
            for (Relic card : cards) assert card.getRequiredTower() == null || towers.contains(card.getRequiredTower());
        }
        List<Relic> reserve = List.of(Relic.GIANTS_RIME, Relic.TREANT_HEART);
        assert OfferDeck.spoils(reserve, RunConfig.STARTERS, true, new Random(1)).get(0).getRarity() == Rarity.RARE;
        List<Relic> owned = Arrays.stream(Relic.values()).filter(r -> r.getRarity() != Rarity.COMMON).toList();
        assert OfferDeck.spoils(owned, RunConfig.STARTERS, true, new Random(1)).get(0).getRarity() == Rarity.COMMON;
        List<Relic> sample = List.of(Relic.APPRENTICE, Relic.EXECUTIONER);
        for (int band = 0; band < 40; band++) {
            final int draw = band;
            Random random = new Random(0) {
                /** Exercises each possible point in the two surviving rarity bands. */
                @Override
                public int nextInt(int bound) { assert bound == 1 || bound == 40; return bound == 1 ? 0 : draw; }
            };
            assert OfferDeck.ordinary(sample, random).orElseThrow() == (band < 30 ? Relic.APPRENTICE : Relic.EXECUTIONER);
        }
        System.out.println("C77 PASS");
    }

    private static void camp() {
        int blueprintCards = 0;
        for (int seed = 0; seed < 1000; seed++) {
            RunInventory pack = new RunInventory(Difficulty.KNIGHT);
            pack.acquire(Relic.GILDED_BANNER);
            pack.credit(100);
            Camp shop = new Camp(pack, RunConfig.Stream.CAMP.draw(seed, 3, 0));
            Set<Relic> unique = new HashSet<>();
            for (int i = 0; i < 3; i++) {
                CampOffer card = shop.getOffer(i).orElseThrow();
                if (card.getBlueprint() != null) {
                    assert i == 0 && !pack.unlocked().contains(card.getBlueprint());
                    blueprintCards++;
                } else {
                    Relic relic = card.getRelic();
                    assert unique.add(relic) && !pack.relics().contains(relic) && relic.getRarity() != Rarity.BOSS;
                    assert relic.getRequiredTower() == null || pack.unlocked().contains(relic.getRequiredTower());
                }
            }
            CampOffer second = shop.getOffer(1).orElseThrow();
            shop.buy(1);
            int wallet = pack.shards();
            shop.buy(1);
            assert shop.isSold(1) && pack.shards() == wallet;
            shop.reroll();
            assert shop.getOffer(1).orElseThrow() == second && pack.shards() == wallet - 3;
            shop.mend();
            assert shop.getMendPrice() == 9 && pack.lives() == 24;
            shop.mend();
            assert shop.getMendPrice() == 12 && pack.lives() == 28;
        }
        assert blueprintCards > 0 && blueprintCards < 1000;
        System.out.println("C78 PASS");
    }

    private static void exhausted() throws ReflectiveOperationException {
        RunInventory pack = new RunInventory(Difficulty.KNIGHT);
        for (Relic relic : Relic.values()) pack.acquire(relic);
        for (TowerType type : RunConfig.BLUEPRINTS) pack.unlock(type);
        pack.credit(90);
        Camp shop = new Camp(pack, new Random(1));
        for (int i = 0; i < 3; i++) assert shop.getOffer(i).isEmpty() && !shop.canBuy(i);
        assert !shop.canReroll();
        shop.reroll();
        assert pack.shards() == 90;
        assert OfferDeck.spoils(pack.relics(), pack.unlocked(), true, new Random(1)).isEmpty();
        assert OfferDeck.blueprints(RunConfig.STARTERS, 2, new Random(1)).size() == 2;
        assert OfferDeck.blueprints(pack.unlocked(), 2, new Random(1)).isEmpty();
        ClimbRun run = ClimbRun.simulation(Difficulty.KNIGHT, 0);
        Field inventoryField = ClimbRun.class.getDeclaredField("inventory");
        inventoryField.setAccessible(true);
        RunInventory last = (RunInventory) inventoryField.get(run);
        for (Relic relic : Relic.values()) if (relic != Relic.WHETSTONE) last.acquire(relic);
        for (TowerType type : RunConfig.BLUEPRINTS) last.unlock(type);
        last.credit(3);
        int[] draws = {0};
        Camp camp = new Camp(last, new Random(0) {
            @Override
            protected int next(int bits) { draws[0]++; return super.next(bits); }
        });
        Field campField = ClimbRun.class.getDeclaredField("camp");
        campField.setAccessible(true);
        campField.set(run, camp);
        Field stageField = ClimbRun.class.getDeclaredField("stage");
        stageField.setAccessible(true);
        stageField.set(run, RunStage.CAMP);

        CampOffer first = camp.getOffer(0).orElseThrow();
        assert first.getRelic() == Relic.WHETSTONE && camp.getOffer(1).isEmpty() && camp.getOffer(2).isEmpty();
        draws[0] = 0;
        assert !camp.canReroll();
        run.reroll();
        assert run.getShards() == 3 && draws[0] == 0;
        assert camp.getOffer(0).orElseThrow() == first && camp.getOffer(1).isEmpty() && camp.getOffer(2).isEmpty();
        assert run.getCommands().getHistory().stream().noneMatch(cmd -> cmd.getAction() == CommandAction.REROLL);
        System.out.println("C79 PASS");
    }
}
