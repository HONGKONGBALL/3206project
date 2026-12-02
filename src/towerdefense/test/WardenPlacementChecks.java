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
    private final int[] shots = new int[GameConfig.MAP_COLS];
    private final double[] damage = new double[GameConfig.MAP_COLS];
    private Enemy warden;
    private int tick;

    static void run(GameMap gate) throws Exception {
        for (int lane = 0; lane < gate.getLanes().size(); lane++) {
            WardenPlacementChecks first = new WardenPlacementChecks();
            WardenPlacementChecks replay = new WardenPlacementChecks();
            first.play(gate, lane);
            replay.play(gate, lane);
            assert first.ledger.equals(replay.ledger);
            assert Arrays.equals(first.shots, replay.shots);
            assert Arrays.equals(first.damage, replay.damage);
            assert first.tick == replay.tick;
            assert first.warden.getExactHp() == replay.warden.getExactHp();
            assert first.warden.getDistanceTravelled() == replay.warden.getDistanceTravelled();
            assert first.shots[8] > 0 && first.shots[10] > 0;
            WeaponFixture.near(Arrays.stream(first.damage).sum(), 4500 - first.warden.getExactHp());
        }
        System.out.println("C90 PASS");
    }

    private void play(GameMap gate, int lane) throws Exception {
        World world = BalanceExampleChecks.summitKit(gate, this);
        warden = SPIRE_WARDEN.spawn(gate.getLanes().get(lane), 10, 6, 1, 1);
        world.addListener(this);
        world.addEnemy(warden);
        world.startNextWave();
        while (world.getState() == GameState.WAVE && tick < 60 * 120) {
            world.update(GameConfig.STEP);
            tick++;
        }
        assert world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER;
        ledger.add(tick + " " + world.getState() + " " + warden.getX() + " " + warden.getY());
    }

    /** Records each emitted weapon payload without changing the firing stats. */
    @Override
    public double outgoingDamage(Tower source, World world, double amount) {
        shots[source.getCol()]++;
        ledger.add(tick + " shot " + source.getCol());
        return amount;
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
