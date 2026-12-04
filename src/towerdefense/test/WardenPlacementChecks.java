/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Replays the summit placement fixture on each actual lane.
 */
package towerdefense.test;

import static towerdefense.climb.ClimbConfig.Form.SPIRE_WARDEN;
import java.util.ArrayList;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.map.GameMap;

/** Deterministic per-tick shot and Warden damage ledgers for the reference placements. */
final class WardenPlacementChecks extends Modifier implements GameListener {
    private final List<String> ledger = new ArrayList<>();
    private final int[] shots;
    private final double[] damage;
    private Enemy warden;
    private int tick;
    private boolean checkpoint;

    private WardenPlacementChecks(int cols) {
        shots = new int[cols];
        damage = new double[cols];
    }

    static void run(GameMap gate) throws Exception {
        for (int lane = 0; lane < gate.getLanes().size(); lane++) {
            WardenPlacementChecks first = new WardenPlacementChecks(gate.cols());
            WardenPlacementChecks replay = new WardenPlacementChecks(gate.cols());
            first.play(gate, lane, null);
            replay.play(gate, lane, null);
            assert first.ledger.equals(replay.ledger);
            assert Arrays.equals(first.shots, replay.shots);
            assert Arrays.equals(first.damage, replay.damage);
            assert first.tick == replay.tick;
            assert first.warden.getExactHp() == replay.warden.getExactHp();
            assert first.warden.getDistanceTravelled() == replay.warden.getDistanceTravelled();
            assert first.shots[11] > 0 && first.shots[14] > 0;
            WeaponFixture.near(Arrays.stream(first.damage).sum(), first.warden.getExactMaxHp() - first.warden.getExactHp());
        }
        System.out.println("C90 PASS");
    }

    static void publish(GameMap gate, SummitEvidence evidence) throws Exception {
        for (int lane = 0; lane < gate.getLanes().size(); lane++) {
            WardenPlacementChecks fixture = new WardenPlacementChecks(gate.cols());
            StringWriter first = new StringWriter(), replay = new StringWriter();
            fixture.play(gate, lane, new PrintWriter(first));
            new WardenPlacementChecks(gate.cols()).play(gate, lane, new PrintWriter(replay));
            if (!first.toString().equals(replay.toString())) throw new AssertionError("Placement replay " + lane);
            evidence.save("placement-" + lane, first.toString());
        }
    }

    private void play(GameMap gate, int lane, PrintWriter out) throws Exception {
        GameMap finalPhase = gate.forBattle();
        finalPhase.switchPhase();
        World world = BalanceExampleChecks.summitKit(finalPhase, this);
        warden = SPIRE_WARDEN.spawn(finalPhase.getLanes().get(lane), 10, 6, 1, 1);
        BattleLedger trace = out == null ? null : new BattleLedger(world, out);
        world.addListener(this);
        world.addEnemy(warden);
        world.startNextWave();
        var route = warden.getRoute();
        int corner = 1;
        while (route.headingAt(corner) == route.headingAt(0)) corner++;
        while (world.getState() == GameState.WAVE && tick < 60 * 120) {
            double d = warden.getDistanceTravelled();
            world.update(GameConfig.STEP);
            if (!checkpoint && d < corner && warden.getDistanceTravelled() >= corner) {
                var turn = route.getTile(corner);
                var position = route.positionAt(warden.getDistanceTravelled());
                WeaponFixture.near(warden.getX(), position.x);
                WeaponFixture.near(warden.getY(), position.y);
                // Only the south stairway turns within range of the south Ballista.
                double gap = turn.distance(13, 14);
                WeaponFixture.near(gap, Math.sqrt(new int[]{100, 194, 5}[lane]));
                assert (gap <= world.getTowerAt(13, 14).getRange()) == (lane == 2);
                checkpoint = true;
                String entry = "checkpoint lane=" + lane + " x=" + turn.x + " y=" + turn.y + " distance=" + gap;
                ledger.add(tick + " " + entry);
                if (trace != null) trace.input(entry);
            }
            tick++;
        }
        assert checkpoint;
        assert world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER;
        if (trace != null) {
            for (Tower source : world.getTowers()) trace.input("source=" + source.getType() + " col="
                    + source.getCol() + " shots=" + shots[source.getCol()] + " damageToWarden=" + damage[source.getCol()]);
        }
        ledger.add(tick + " " + world.getState() + " " + warden.getX() + " " + warden.getY());
    }

    /** Counts actual launches, including poison applications. */
    @Override
    public void onTowerFired(Tower source, Enemy target) {
        shots[source.getCol()]++;
        ledger.add(tick + " shot " + source.getCol() + " " + target.getSpawnId());
    }

    /** Records the attacking tower and actual Warden HP removed. */
    @Override
    public void onEnemyDamaged(Enemy enemy, Tower source, double hpLost) {
        if (enemy == warden) {
            damage[source.getCol()] += hpLost;
            ledger.add(tick + " damage " + source.getCol() + " " + hpLost + " " + enemy.getDistanceTravelled());
        }
    }

    /** Records blast coordinates for replay. */
    @Override
    public void onBlast(double x, double y) { ledger.add(tick + " blast " + x + " " + y); }

    /** Records defeated enemy IDs for replay. */
    @Override
    public void onEnemyKilled(Enemy enemy) { ledger.add(tick + " kill " + enemy.getSpawnId()); }

    /** Records escaped enemy IDs for replay. */
    @Override
    public void onEnemyEscaped(Enemy enemy) { ledger.add(tick + " escape " + enemy.getSpawnId()); }

    /** Records cleared waves for replay. */
    @Override
    public void onWaveCleared(int wave) { ledger.add(tick + " clear " + wave); }

    /** Records the floor outcome for replay. */
    @Override
    public void onGameEnded(boolean victory) { ledger.add(tick + " end " + victory); }
}
