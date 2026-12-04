/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Tests acquisition footprints, overlapping banner credits, and both mastery rankings.
 */
package towerdefense.climb.sim;

import static towerdefense.climb.ClimbConfig.Form.*;
import static towerdefense.climb.tower.Mastery.*;
import static towerdefense.entity.tower.TowerType.*;
import java.awt.Point;
import java.io.File;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.core.GameConfig;
import towerdefense.entity.tower.Tower;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;
import towerdefense.map.TileType;

/** Runs the frozen policy examples and emits their weighted column contributions. */
public final class PolicyChecks {
    // The outer stairway Ballista covers 17 road cells beside its east and south banner sites.
    private static int site(GameMap gate) { return 9 * gate.cols() + 16; }

    private PolicyChecks() { }

    /** Verifies both weighting scenarios and prints the pre-tuning rankings to stdout. */
    public static void main(String[] args) throws Exception {
        PrintWriter out = new PrintWriter(System.out, true);
        run(out);
    }

    /** Checks the real purchase evaluator and paired verdicts in the headless suite. */
    public static void run() throws Exception {
        run(new PrintWriter(java.io.Writer.nullWriter()));
    }

    private static void run(PrintWriter out) throws Exception {
        GameMap gate = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        footprint();
        banners(gate);
        titheReturns(gate);
        referrals();
        beacons();
        verdicts();
        out.println("inputs\twave\tmastery\tImpGain\tImpWeight\tWardenGain\tWardenWeight\tweightedGain\tgold\tperGold\torder\tfixtureLabel\tstatManifestDigest\tnumbersDigest");
        for (boolean boss : new boolean[]{false, true}) {
            ranking(gate, boss, true, out);
            ranking(gate, boss, false, out);
        }
    }

    private static void footprint() throws Exception {
        GameMap twoMarks = new GameMap(new TileType[1][9], new PathRoute(List.of(new Point(4, 0), new Point(8, 0))));
        RoadFootprints roads = new RoadFootprints(twoMarks);
        check(roads.count(0, -1, RAILGUN.stats().minimum(), RAILGUN.getRange()) == 1);
        check(roads.count(0, -1, 4, 8) == 2);
        check(roads.railgunCount(0, 1) == 2);
        GameMap crossroads = MapLoader.loadClimb(new File("data/maps/climb/old_crossroads.txt"));
        RoadFootprints map = new RoadFootprints(crossroads);
        int a = 11 * GameConfig.MAP_COLS + 7;
        int b = 7 * GameConfig.MAP_COLS;
        check(map.count(a, -1, 0, 4.5) == 3 && map.count(b, -1, 0, 4.5) == 3);
        double first = map.railgunCount(a, 3);
        double second = map.railgunCount(b, 3);
        check(first == 3 + 2.0 / 3 && second == 3);
        ShopMove better = new ShopMove(GameConfig.MAP_COLS, CommandAction.FUSE, RAILGUN, null, false, a, a - 1, 60, first);
        check(better.beats(new ShopMove(GameConfig.MAP_COLS, CommandAction.FUSE, RAILGUN, null, false, b, b + 1, 60, second)));
    }

    private static void beacons() throws Exception {
        TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        for (TileType[] row : tiles) java.util.Arrays.fill(row, TileType.GROUND);
        java.util.ArrayList<Point> line = new java.util.ArrayList<>();
        for (int x = 0; x < GameConfig.MAP_COLS; x++) line.add(new Point(x, 5));
        GameMap map = new GameMap(tiles, new PathRoute(line));
        List<SpawnGroup> groups = List.of(group(GOBLIN, 10));
        WaveValues values = new WaveValues(groups);
        World world = World.climb(map, groups, Modifier.NONE, 1, 20, false, List.of(CHILL_BEACON));
        RoadFootprints roads = new RoadFootprints(map);
        int north = 4 * GameConfig.MAP_COLS + 9;
        int south = 6 * GameConfig.MAP_COLS + 9;
        BoardValue.Piece beacon = BoardValue.Piece.build(CHILL_BEACON);
        BoardValue empty = new BoardValue(world, roads, values);
        check(values.support(1, 1) != 0);
        double radius = CHILL_BEACON.stats().range(1);
        long covered = line.stream().filter(p -> p.distance(9, 4) <= radius).count();
        check(Math.abs(empty.gain(north, beacon, -1) - covered * values.support(1, 1)) < 1e-9);
        check(SupportField.speed(1) == .75 && SupportField.exposure(1) == .10);
        world.placeTower(CHILL_BEACON, 9, 4);
        BoardValue one = new BoardValue(world, roads, values);
        check(one.gain(south, beacon, -1) == 0);
        check(Math.abs(one.gain(south + 1, beacon, -1) - values.support(1, 1)) < 1e-9);
    }

    private static SpawnGroup group(Form form, int count) {
        return new SpawnGroup(6, form, count, form.getInterval(), 0, 10, false);
    }

    private static void banners(GameMap gate) throws Exception {
        List<SpawnGroup> groups = List.of(group(SHIELDBEARER, 6));
        World world = World.climb(gate, groups, Modifier.NONE, 10, 20, false, List.of(BALLISTA, WAR_BANNER));
        world.getPlayer().earn(1000);
        Tower gun = world.placeTower(BALLISTA, 16, 9);
        Tower first = world.placeTower(WAR_BANNER, 17, 9);
        world.upgradeTower(first);
        world.upgradeTower(first);
        ClimbAuras.evaluate(world);
        check(Math.ceil(60 * gun.getInterval()) == 51);
        RoadFootprints roads = new RoadFootprints(gate);
        WaveValues values = new WaveValues(groups);
        BoardValue board = new BoardValue(world, roads, values);
        int other = site(gate) + gate.cols();
        BoardValue.Piece projected = new BoardValue.Piece(WAR_BANNER, 3, null, false, Integer.MAX_VALUE, true);
        check(board.gain(other, projected, -1) == 0);
        Tower second = world.placeTower(WAR_BANNER, 16, 10);
        world.upgradeTower(second);
        world.upgradeTower(second);
        ClimbAuras.evaluate(world);
        check(Math.ceil(60 * gun.getInterval()) == 51);
        board = new BoardValue(world, roads, values);
        double expected = (values.value(WAR_BANNER, 3, TITHE, false) - values.value(WAR_BANNER, 3, null, false))
                * roads.count(site(gate), -1, 0, gun.getRange());
        check(Math.abs(board.gain(other, board.at(other).master(TITHE), -1) - expected) < 1e-9);
    }

    private static void ranking(GameMap gate, boolean boss, boolean fixed, PrintWriter out) throws Exception {
        List<SpawnGroup> groups = boss ? List.of(group(IMP, 90), group(SPIRE_WARDEN, 1)) : List.of(group(IMP, 90));
        WaveValues values = new WaveValues(groups);
        RoadFootprints roads = new RoadFootprints(gate);
        int tiles = roads.count(site(gate), -1, 0, BALLISTA.stats().range(3));
        check(tiles == 17);
        World world = World.climb(gate, groups, Modifier.NONE, 10, 20, false, List.of(BALLISTA));
        Tower gun = world.placeTower(BALLISTA, 16, 9);
        world.upgradeTower(gun);
        world.upgradeTower(gun);
        world.getPlayer().spend(world.getPlayer().getGold() - SIEGE_BOLT.getCost());
        BoardValue board = new BoardValue(world, roads, values);
        ShopMove best = null;
        for (Mastery m : List.of(SIEGE_BOLT, REPEATER)) {
            double imp = fixed ? (m == SIEGE_BOLT ? 8 : 4) : gain(tiles, m, IMP);
            double warden = fixed ? (m == SIEGE_BOLT ? 2 : 10) : gain(tiles, m, SPIRE_WARDEN);
            double weighted = values.weighted(form -> form == IMP ? imp : warden);
            if (!fixed) check(Math.abs(weighted - board.gain(site(gate), board.at(site(gate)).master(m), -1)) < 1e-9);
            ShopMove move = new ShopMove(gate.cols(), CommandAction.MASTER, BALLISTA, m, false, site(gate), -1, m.getCost(), weighted);
            if (move.beats(best)) best = move;
            int rank = (m == (fixed && boss ? REPEATER : SIEGE_BOLT)) ? 1 : 2;
            out.printf(Locale.ROOT, "%s\t%s\t%s\t%.17g\t%.1f\t%.17g\t%.1f\t%.17g\t%d\t%.17g\t%d\t%s\t%s\t%s%n",
                    fixed ? "fixed" : "table", boss ? "summit-6" : "imp-only", m.name(), imp, boss ? .5 : 1,
                    warden, boss ? .5 : 0, weighted, m.getCost(), weighted / m.getCost(), rank,
                    BuildIdentity.LABEL, BuildIdentity.MANIFEST, BuildIdentity.NUMBERS);
        }
        check(best.option().equals((fixed && boss ? REPEATER : SIEGE_BOLT).name()));
    }

    private static void titheReturns(GameMap gate) throws Exception {
        for (boolean apprentice : new boolean[]{false, true}) {
            Modifier rules = apprentice ? towerdefense.climb.run.Relic.APPRENTICE.newModifier() : Modifier.NONE;
            World world = World.climb(gate, List.of(group(GOBLIN, 1)), rules, 10, 20, false, List.of(BALLISTA, WAR_BANNER));
            world.getPlayer().earn(1000);
            Tower receiver = world.placeTower(BALLISTA, 16, 9);
            towerdefense.climb.tower.ClimbTower banner =
                    (towerdefense.climb.tower.ClimbTower) world.placeTower(WAR_BANNER, 17, 9);
            world.upgradeTower(banner);
            world.upgradeTower(banner);
            int before = world.getPlayer().getGold();
            world.masterTower(banner, TITHE);
            int fee = before - world.getPlayer().getGold();
            check(fee == (apprentice ? 20 : 40));
            for (int k = 1; k <= 50; k++) {
                towerdefense.entity.enemy.Enemy victim = GOBLIN.spawn(gate.getRoute(), 1, 1, 1, 0);
                world.addEnemy(victim);
                world.strike(victim, 10000, towerdefense.entity.enemy.DamageKind.HIT, receiver);
                check(banner.getTitheKills() == k);
                int net = world.getPlayer().getGold() - before - k * GOBLIN.getGold();
                if (k == fee) check(net == 0);
                if (k == 50) check(net == (apprentice ? 30 : 10));
            }
        }
    }

    private static void referrals() {
        OptionSample gap = new OptionSample("fixture");
        for (int i = 0; i < 100; i++) {
            gap.add(false, true, i < 10);
            gap.add(false, false, i < 80);
        }
        check(gap.sufficient() && gap.disputed() && gap.adoption().equals("WITHIN_BAND"));
    }

    private static void verdicts() {
        for (boolean economic : new boolean[]{false, true}) {
            String[] hold = branch(false, 5, 1, economic);
            PairVerdict spend = new PairVerdict(economic);
            PairVerdict cap = new PairVerdict(economic);
            PairVerdict waves = new PairVerdict(economic);
            for (int i = 0; i < OptionSample.TARGET; i++) {
                spend.compare(branch(i < 6, 5, 2, economic), hold);
                cap.compare(branch(i < 27, 5, 2, economic), hold);
                waves.compare(branch(false, i < 15 ? 6 : 4, 2, economic), hold);
            }
            check(spend.outcome().equals(economic ? "PASS" : "FAIL_BRANCH_DECISIONS"));
            check(cap.outcome().equals("FAIL_WIN_GAP"));
            check(waves.outcome().equals("PASS"));
        }
    }

    private static String[] branch(boolean won, int waves, int shards, boolean economic) {
        String use = economic ? "1" : "0";
        return new String[]{won ? "WIN" : "LOSS", "5", Integer.toString(waves), "1", "3",
                Integer.toString(shards), "42", use, use, economic ? "CALL" : "", "", ""};
    }

    private static double gain(int tiles, Mastery m, Form form) {
        return tiles * (ReferenceValues.value(BALLISTA, 3, m, false, form)
                - ReferenceValues.value(BALLISTA, 3, null, false, form));
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Purchase-policy fixture mismatch.");
    }
}
