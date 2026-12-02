/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Selects doors, rewards and camp transactions for the reference players.
 */
package towerdefense.climb.sim;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import towerdefense.climb.run.*;
import towerdefense.entity.tower.TowerType;

/** The choices made between battles by a single scripted player. */
final class ScreenPolicy {
    private static final Set<Relic> ECONOMY = EnumSet.of(Relic.QUARTERMASTER, Relic.SCRAP_DEALER,
            Relic.EARLY_BIRD, Relic.EMBER_PURSE, Relic.APPRENTICE, Relic.MASTER_SMITH);
    private final boolean competent;
    private final ShopPolicy shop;
    private final Set<Relic> offered = EnumSet.noneOf(Relic.class);
    private final String fork;
    private final boolean take;
    private boolean forked;
    private int forkFloor;

    ScreenPolicy(boolean competent, ShopPolicy shop, String fork, boolean take) {
        this.competent = competent;
        this.shop = shop;
        this.fork = fork;
        this.take = take;
    }

    Set<Relic> opportunities() { return offered; }

    boolean forked() { return forked; }

    int door(ClimbRun run) {
        int best = 0;
        if (competent && run.getLives() >= 12) {
            for (int i = 1; i < run.getDoors().size(); i++) {
                if (run.getDoors().get(i).getOmen().getBonus() > run.getDoors().get(best).getOmen().getBonus()) best = i;
            }
        }
        return best;
    }

    private int rank(Relic relic, ClimbRun run) {
        TowerType most = run.getUnlocked().get(0);
        for (TowerType type : run.getUnlocked()) if (shop.builds(type) > shop.builds(most)) most = type;
        if (relic.getRequiredTower() == most) return 0;
        if (relic.getRarity() == Rarity.BOSS) return 1;
        if (relic.getRarity() == Rarity.RARE) return 2;
        if (ECONOMY.contains(relic)) return 3;
        return 4;
    }

    void rewards(ClimbRun run) {
        if (run.getStage() == RunStage.SPOILS) {
            List<Relic> cards = run.getSpoils();
            offered.addAll(cards);
            int best = -1;
            for (int i = 0; i < cards.size(); i++) {
                Relic relic = cards.get(i);
                if (!forked && relic.name().equals(fork)) {
                    forkFloor = run.getFloor();
                    forked = true;
                    if (take) { best = i; break; }
                    continue;
                }
                if (best < 0 || competent && rank(relic, run) < rank(cards.get(best), run)) best = i;
            }
            if (best < 0) run.skipSpoils();
            else run.takeSpoils(best);
        }
        if (run.getStage() == RunStage.BLUEPRINT) run.takeBlueprint(0);
        if (run.getStage() == RunStage.CAMP) {
            if (competent) shopCamp(run);
            run.leaveCamp();
        }
    }

    private void shopCamp(ClimbRun run) {
        Camp camp = run.getCamp();
        int held = -1;
        for (int i = 0; i < 3; i++) {
            if (!camp.canBuy(i)) continue;
            CampOffer offer = camp.getOffer(i).orElseThrow();
            if (offer.getRelic() != null) offered.add(offer.getRelic());
        }
        for (int i = 0; i < 3; i++) {
            if (!camp.canBuy(i)) continue;
            CampOffer card = camp.getOffer(i).orElseThrow();
            if (!forked && card.getRelic() != null && card.getRelic().name().equals(fork)) {
                forkFloor = run.getFloor();
                forked = true;
                if (take) run.buy(i); else held = i;
                break;
            }
        }
        if (camp.canBuy(0) && camp.getOffer(0).orElseThrow().getBlueprint() != null) run.buy(0);
        while (run.getLives() <= 10 && camp.canMend()) run.mend();
        int slot;
        while ((slot = bestCampRelic(run, held)) >= 0) run.buy(slot);
    }

    private int bestCampRelic(ClimbRun run, int held) {
        int slot = -1;
        int priority = Integer.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            if (i == held || !run.getCamp().canBuy(i)) continue;
            Relic relic = run.getCamp().getOffer(i).orElseThrow().getRelic();
            if (forked && !take && run.getFloor() == forkFloor && relic.name().equals(fork)) continue;
            int value = rank(relic, run);
            if (value < priority) { slot = i; priority = value; }
        }
        return slot;
    }
}
