/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Executes frozen countdown spending and records distinct legal and purchased options.
 */
package towerdefense.climb.sim;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Set;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameState;
import towerdefense.core.TowerActions;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import static towerdefense.entity.tower.TowerType.*;

final class ShopPolicy {
    interface Input { void apply(CommandAction action, String... args); }

    private final boolean competent;
    private final String forkOption;
    private final boolean take;
    private final Set<String> opportunities = new LinkedHashSet<>();
    private final Set<String> taken = new LinkedHashSet<>();
    private final EnumMap<TowerType, Integer> builds = new EnumMap<>(TowerType.class);
    private int currentFloor;
    private int opening;
    private RoadFootprints roads;
    private int forkFloor;
    private int forkWave;
    private String forkAction = "";
    private int titheSite = -1;
    private int titheFee;
    private ClimbTower testedTithe;
    private String titheIdentity = "";

    ShopPolicy(boolean competent) { this(competent, null, false); }

    ShopPolicy(boolean competent, String option, boolean take) {
        this.competent = competent;
        this.forkOption = option;
        this.take = take;
    }

    Set<String> opportunities() { return Set.copyOf(opportunities); }
    Set<String> taken() { return Set.copyOf(taken); }
    int builds(TowerType type) { return builds.getOrDefault(type, 0); }
    boolean forked() { return forkFloor != 0; }
    String forkAction() { return forkAction; }

    int titheKills() { return testedTithe == null ? 0 : testedTithe.getTitheKills(); }
    int titheFee() { return titheFee; }
    String titheIdentity() { return titheIdentity; }

    void countdown(ClimbRun run) {
        countdown(run, null);
    }

    void countdown(ClimbRun run, TransactionProbe probe) {
        countdown(run.getWorld(), run.getFloor(), (action, args) -> {
            run.getCommands().enqueue(action, reason -> {
                if (!reason.isEmpty()) throw new IllegalStateException(reason);
            }, args);
            run.getCommands().drain();
        }, probe);
    }

    void countdown(World world, int floor, Input input) {
        countdown(world, floor, input, null);
    }

    private void countdown(World world, int floor, Input input, TransactionProbe probe) {
        if (world.getState() != GameState.BUILD) throw new IllegalStateException("Countdown required.");
        if (currentFloor != floor) {
            opening = 0;
            currentFloor = floor;
        }
        int wave = world.getCurrentWave() + 1;
        if (roads == null || roads.route != world.getMap().getRoute()) roads = new RoadFootprints(world.getMap());
        WaveValues values = new WaveValues(world.getWaveGroups(wave));
        boolean firstDecision = true;
        while (true) {
            BoardValue board = new BoardValue(world, roads, values);
            if (probe != null && probe.spend(world, board, input, this, firstDecision)) {
                firstDecision = false;
                continue;
            }
            firstDecision = false;
            Choice choice = new Choice(world, board, floor, wave);
            choice.enumerate();
            boolean wasForked = forked();
            ShopMove move = choice.choose();
            if (!wasForked && forked() && titheSite >= 0 && !take) continue;
            if (move == null) return;
            move.apply(input);
            accepted(move);
            if (probe != null) probe.purchased(move);
        }
    }

    void accepted(ShopMove move) {
        if (move.build()) builds.merge(move.type(), 1, Integer::sum);
        move.count(taken);
        move.count(opportunities);
    }

    boolean held(ShopMove move, int floor, int activeWave) {
        return !take && forkFloor == floor && forkWave == activeWave
                && (move.holdKey().equals(forkOption) || titheSite >= 0 && move.changesSite(titheSite));
    }

    private final class Choice {
        private final World world;
        private final BoardValue board;
        private final int floor;
        private final int wave;
        private final int lanes;
        private final int gold;
        private ShopMove best;
        private ShopMove alternative;
        private ShopMove forced;
        private ShopMove queued;
        private int queuedRoads = -1;
        private int naiveRoads = -1;
        private boolean free;

        Choice(World world, BoardValue board, int floor, int wave) {
            this.world = world;
            this.board = board;
            this.floor = floor;
            this.wave = wave;
            gold = world.getPlayer().getGold();
            lanes = world.getMap().getLanes().size();
        }

        private boolean inOpening() {
            return competent && opening < (floor == 1 ? lanes : 2 * lanes);
        }

        private TowerType queuedType() { return opening < lanes ? BALLISTA : CHILL_BEACON; }

        void enumerate() {
            for (int site = 0; site < world.getMap().cols() * world.getMap().rows(); site++) {
                if (!world.canPlace(site % world.getMap().cols(), site / world.getMap().cols())) continue;
                free = true;
                for (TowerType type : world.getBuildTypes()) {
                    int cost = world.getBuildCost(type);
                    if (cost > gold) continue;
                    double gain = competent ? board.gain(site, BoardValue.Piece.build(type), -1) : 0;
                    ShopMove move = new ShopMove(world.getMap().cols(), CommandAction.BUILD, type, null, false, site, -1, cost, gain);
                    consider(move);
                    if (inOpening() && type == queuedType()) {
                        int count = board.buildCount(type, site, opening % lanes);
                        if (count > queuedRoads) {
                            queued = move;
                            queuedRoads = count;
                        }
                    }
                    if (!competent && type.stats().interval() > 0) pickNaive(move);
                }
            }
            for (Tower tower : world.getTowers()) changes((ClimbTower) tower);
        }

        private void pickNaive(ShopMove move) {
            int count = board.buildCount(move.type(), move.site(), -1);
            if (best == null || move.price() < best.price()
                    || move.price() == best.price() && move.type().ordinal() < best.type().ordinal()
                    || move.type() == best.type() && (count > naiveRoads
                    || count == naiveRoads && move.site() < best.site())) {
                best = move;
                naiveRoads = count;
            }
        }

        private void changes(ClimbTower tower) {
            int site = BoardValue.site(tower, world.getMap().cols());
            BoardValue.Piece piece = board.at(site);
            TowerActions shop = world.getTowerActions();
            if (!tower.isMaxLevel()) {
                if (tower.getUpgradeCost() <= gold) consider(new ShopMove(world.getMap().cols(), CommandAction.UPGRADE, tower.getType(), null,
                        false, site, -1, tower.getUpgradeCost(), board.gain(site, piece.upgrade(), -1), tower.getLevel() + 1));
                return;
            }
            if (tower.isHybrid()) return;
            if (tower.getMastery() == null) {
                for (Mastery m : shop.masteryChoices(tower)) {
                    int cost = shop.getMasteryCost(m);
                    if (cost <= gold) consider(new ShopMove(world.getMap().cols(), CommandAction.MASTER, tower.getType(), m, false,
                            site, -1, cost, board.gain(site, piece.master(m), -1)));
                }
            }
            if (shop.getFusionCost() > gold) return;
            for (Tower other : shop.fusionPartners(tower)) {
                ClimbTower result = ClimbTower.fusionOf(tower, (ClimbTower) other);
                result.assignCreationId(Integer.MAX_VALUE);
                int partner = BoardValue.site(other, world.getMap().cols());
                consider(new ShopMove(world.getMap().cols(), CommandAction.FUSE, result.getType(), null, result.isStandard(),
                        site, partner, shop.getFusionCost(), board.gain(site, new BoardValue.Piece(result), partner)));
            }
        }

        private void consider(ShopMove move) {
            move.count(opportunities);
            boolean match = move.holdKey().equals(forkOption);
            if (held(move, floor, wave) || (titheSite >= 0 && floor == forkFloor && move.changesSite(titheSite))) return;
            if (match && !forked() && move.beats(forced)) forced = move;
            if (!competent || !move.productive()) return;
            if (move.beats(best)) best = move;
            if (!match && move.beats(alternative)) alternative = move;
        }

        ShopMove choose() {
            if (forced != null) {
                forkFloor = floor;
                forkWave = wave;
                if (Mastery.TITHE.name().equals(forkOption)) {
                    titheSite = forced.site();
                    titheIdentity = "floor=" + floor + " wave=" + wave + " " + forced.identity();
                    if (take) {
                        titheFee = forced.price();
                        testedTithe = (ClimbTower) world.getTowerAt(titheSite % world.getMap().cols(), titheSite / world.getMap().cols());
                    }
                }
                ShopMove decision;
                if (take) {
                    decision = forced;
                    if (queued != null && decision.build() && decision.type() == queuedType()) opening++;
                } else {
                    decision = titheSite >= 0 ? null : normalChoice(true);
                }
                forkAction = "floor=" + floor + " wave=" + wave + " candidate=" + forced.description()
                        + " decision=" + (decision == null ? "hold" : decision.description());
                return decision;
            }
            return normalChoice(!take && forkFloor == floor && forkWave == wave);
        }

        private ShopMove normalChoice(boolean hold) {
            if (inOpening()) {
                if (!free) opening = lanes * 2;
                else if (hold && queuedType().name().equals(forkOption)) return alternative;
                else {
                    if (queued != null) opening++;
                    return queued;
                }
            }
            return hold ? alternative : best;
        }
    }
}
