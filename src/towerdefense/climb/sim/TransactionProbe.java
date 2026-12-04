/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises the first preregistered use of an economic relic in each fork.
 */
package towerdefense.climb.sim;

import java.util.Set;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.run.RunConfig;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.TowerActions;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

final class TransactionProbe {
    private static final Set<String> RELICS = Set.of("QUARTERMASTER", "SCRAP_DEALER", "APPRENTICE",
            "MASTER_SMITH", "EARLY_BIRD", "EMBER_PURSE");
    // The summit fusion pair overlooks the outer junction, with the reserve beside the Tesla.
    private static final int[] BALLISTA_SITE = {132, 96, 134, 284};
    private static final int[] RESERVE_SITE = {67, 155, 111, 313};
    private static final int[] TESLA_SITE = {133, 95, 154, 314};
    private final String option;
    private boolean active;
    private int floor;
    private int wave;
    private int shardsAtEntry;
    private int opportunities;
    private int uses;
    private int callPayment;
    private int settlement;
    private String identity = "";
    private String description = "";

    TransactionProbe(String option) { this.option = option; }

    void enter(ClimbRun run, boolean forked) {
        active = forked && RELICS.contains(option) && opportunities == 0;
        floor = run.getFloor();
        wave = 1;
        shardsAtEntry = run.getShards();
    }

    static boolean economic(String name) { return RELICS.contains(name) || name.equals("TITHE"); }

    int opportunities() { return opportunities; }
    int uses() { return uses; }
    String identity() { return identity; }
    String description() { return description; }
    int callPayment() { return callPayment; }
    int settlement() { return settlement; }
    boolean deadlinePending() { return active && option.equals("EARLY_BIRD"); }

    void deadline(ClimbRun run) {
        if (!deadlinePending()) return;
        World world = run.getWorld();
        if (world.getState() != GameState.BUILD) return;
        double remaining = world.getSecondsToNextWave();
        double half = GameConfig.NEXT_WAVE_DELAY / 2;
        if (remaining > half + GameConfig.TIME_EPSILON) return;
        int gold = world.getPlayer().getGold();
        run.getCommands().enqueue(CommandAction.CALL, reason -> {
            if (!reason.isEmpty()) throw new IllegalStateException(reason);
        });
        run.getCommands().drain();
        callPayment = world.getPlayer().getGold() - gold;
        record(true, "CALL", "CALL remaining=" + half + " income=" + callPayment);
    }

    void settled(ClimbRun run) {
        if (!active || !option.equals("EMBER_PURSE") || run.getFloorsCleared() < floor) return;
        settlement = run.getShards() - shardsAtEntry;
        wave = run.getWorld().getCurrentWave();
        record(true, "SETTLE", "SETTLE shards=" + settlement);
    }

    boolean prepareSale(ClimbRun run, ShopPolicy shop) {
        World world = run.getWorld();
        if (!active || !option.equals("SCRAP_DEALER") || world.getCurrentWave() != 0) return false;
        int act = RunConfig.act(floor).ordinal();
        ShopPolicy.Input input = (action, args) -> {
            run.getCommands().enqueue(action, reason -> {
                if (!reason.isEmpty()) throw new IllegalStateException(reason);
            }, args);
            run.getCommands().drain();
        };
        buy(build(world, TowerType.CHILL_BEACON, TESLA_SITE[act]), input, shop);
        buy(build(world, TowerType.BALLISTA, BALLISTA_SITE[act]), input, shop);
        buy(build(world, TowerType.TESLA_COIL, RESERVE_SITE[act]), input, shop);
        buy(prepare(world, TowerType.TESLA_COIL, RESERVE_SITE[act]), input, shop);
        int reserve = world.getBuildCost(TowerType.BALLISTA);
        for (int site : new int[]{RESERVE_SITE[act], TESLA_SITE[act], TESLA_SITE[act]}) {
            Tower parent = world.getTowerAt(site % world.getMap().cols(), site / world.getMap().cols());
            ShopMove upgrade = prepare(world, parent.getType(), site);
            if (upgrade != null && upgrade.price() + reserve <= world.getPlayer().getGold()) buy(upgrade, input, shop);
        }
        return true;
    }

    private static void buy(ShopMove move, ShopPolicy.Input input, ShopPolicy shop) {
        move.apply(input);
        shop.accepted(move);
    }

    void purchased(ShopMove move) {
        if (active && option.equals("QUARTERMASTER") && move.build()) record(true, move.identity(), move.description());
    }

    private void record(boolean used, String transaction, String detail) {
        opportunities++;
        if (used) uses++;
        identity = "floor=" + floor + " wave=" + wave + " " + transaction;
        description = "floor=" + floor + " wave=" + wave + " " + detail;
        active = false;
    }

    boolean spend(World world, BoardValue board, ShopPolicy.Input input, ShopPolicy shop, boolean firstDecision) {
        if (!active) return false;
        wave = world.getCurrentWave() + 1;
        if (option.equals("QUARTERMASTER")) {
            ShopMove build = build(world, TowerType.BALLISTA, BALLISTA_SITE[RunConfig.act(floor).ordinal()]);
            buy(build, input, shop);
            purchased(build);
            return true;
        }
        if (option.equals("SCRAP_DEALER") && firstDecision && wave > 1) {
            return redeploy(world, board, input, shop);
        }
        if (!option.equals("APPRENTICE") && !option.equals("MASTER_SMITH")) return false;
        int act = RunConfig.act(floor).ordinal();
        ShopMove purchase = prepare(world, TowerType.BALLISTA, BALLISTA_SITE[act]);
        if (purchase == null && option.equals("MASTER_SMITH")) {
            purchase = prepare(world, TowerType.TESLA_COIL, TESLA_SITE[act]);
        }
        if (purchase != null) {
            if (purchase.price() > world.getPlayer().getGold()) return false;
            buy(purchase, input, shop);
            return true;
        }
        ShopMove use = craft(world);
        boolean funded = world.getPlayer().getGold() >= use.price();
        record(funded, use.identity(), (funded ? "purchase " : "hold ") + use.description());
        if (funded) buy(use, input, shop);
        return funded;
    }

    private ShopMove craft(World world) {
        TowerActions actions = world.getTowerActions();
        int act = RunConfig.act(floor).ordinal();
        int site = BALLISTA_SITE[act];
        if (option.equals("APPRENTICE")) {
            return new ShopMove(world.getMap().cols(), CommandAction.MASTER, TowerType.BALLISTA, Mastery.SIEGE_BOLT,
                    false, site, -1, actions.getMasteryCost(Mastery.SIEGE_BOLT), 0);
        }
        return new ShopMove(world.getMap().cols(), CommandAction.FUSE, TowerType.RAILGUN, null, false,
                site, TESLA_SITE[act], actions.getFusionCost(), 0);
    }

    private static ShopMove prepare(World world, TowerType type, int site) {
        Tower parent = world.getTowerAt(site % world.getMap().cols(), site / world.getMap().cols());
        if (parent == null) return build(world, type, site);
        if (parent.getType() != type) throw new IllegalStateException("Registered parent site occupied.");
        return parent.isMaxLevel() ? null : new ShopMove(world.getMap().cols(), CommandAction.UPGRADE, type, null, false,
                site, -1, parent.getUpgradeCost(), 0, parent.getLevel() + 1);
    }

    private static ShopMove build(World world, TowerType type, int site) {
        return new ShopMove(world.getMap().cols(), CommandAction.BUILD, type, null, false, site, -1, world.getBuildCost(type), 0);
    }

    private boolean redeploy(World world, BoardValue board, ShopPolicy.Input input, ShopPolicy shop) {
        Tower sell = null;
        for (Tower t : world.getTowers()) {
            if (!t.getType().isClimbBase() || !t.aimsAtTargets() || t.getLevel() != 1
                    || world.getTowerActions().getPaid(t) != t.getType().getCost()) continue;
            if (sell == null || BoardValue.site(t, world.getMap().cols()) < BoardValue.site(sell, world.getMap().cols())) sell = t;
        }
        if (sell == null) return false;
        TowerType type = sell.getType();
        int site = -1;
        int roads = -1;
        for (int i = 0; i < world.getMap().cols() * world.getMap().rows(); i++) {
            if (!world.canPlace(i % world.getMap().cols(), i / world.getMap().cols())) continue;
            int count = board.buildCount(type, i, -1);
            if (count > roads) {
                site = i;
                roads = count;
            }
        }
        if (site < 0) return false;
        ShopMove replacement = new ShopMove(world.getMap().cols(), CommandAction.BUILD, type, null, false, site, -1, world.getBuildCost(type), 0);
        int refund = world.getTowerActions().getRefund(sell);
        boolean funded = world.getPlayer().getGold() + refund >= replacement.price();
        record(funded, "SELL " + sell.getCol() + "," + sell.getRow() + " " + replacement.identity(), (funded ? "sell " : "hold sale ") + sell.getCol() + "," + sell.getRow()
                + " refund=" + refund + " redeploy=" + replacement.description());
        if (funded) {
            input.apply(CommandAction.SELL, Integer.toString(sell.getCol()), Integer.toString(sell.getRow()));
            buy(replacement, input, shop);
        }
        return funded;
    }
}
