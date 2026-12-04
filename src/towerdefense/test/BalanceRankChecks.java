/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Measures Imp and Warden action values for the Ballista mastery ranking.
 */
package towerdefense.test;

import static towerdefense.climb.ClimbConfig.Form.IMP;
import static towerdefense.climb.ClimbConfig.Form.SPIRE_WARDEN;
import static towerdefense.entity.tower.TowerType.BALLISTA;
import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameListener;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

/** Runs the two reference columns used to rank a summit Ballista's mastery purchases. */
final class BalanceRankChecks implements GameListener {
    private final Form column;
    private double score;

    private BalanceRankChecks(Form column) { this.column = column; }

    static void run(GameMap gate) throws Exception {
        int sites = footprint(gate);
        double[][] values = new double[2][4];
        for (int i = 0; i < 2; i++) {
            Form column = i == 0 ? IMP : SPIRE_WARDEN;
            values[i][0] = new BalanceRankChecks(column).play(false, null);
            values[i][1] = new BalanceRankChecks(column).play(true, null);
            values[i][2] = new BalanceRankChecks(column).play(true, Mastery.SIEGE_BOLT);
            values[i][3] = new BalanceRankChecks(column).play(true, Mastery.REPEATER);
        }
        assert sites == 17;
        double[][] expected = {{18, 20, 20, 20},
                {13.6888888889, 25.4222222222, (Boolean.getBoolean("climb.baseline") ? 29.2444444444 : 35.4666666667), 27.6088888889}};
        for (int i = 0; i < expected.length; i++) {
            for (int j = 0; j < expected[i].length; j++) WeaponFixture.near(values[i][j], expected[i][j]);
        }
        double impSiege = (values[0][2] - values[0][1]) * sites;
        double impRepeater = (values[0][3] - values[0][1]) * sites;
        assert impSiege == impRepeater && impSiege == 0;
        double finalSiege = (impSiege + (values[1][2] - values[1][1]) * sites) / 2;
        double finalRepeater = (impRepeater + (values[1][3] - values[1][1]) * sites) / 2;
        WeaponFixture.near(finalSiege, Boolean.getBoolean("climb.baseline") ? 32.4888888889 : 85.3777777778);
        WeaponFixture.near(finalRepeater, 18.5866666667);
        assert finalSiege / Mastery.SIEGE_BOLT.getCost() > finalRepeater / Mastery.REPEATER.getCost();
    }

    private static int footprint(GameMap gate) {
        // The Ballista east of the south stairway covers 17 distinct outer road cells.
        Set<Point> tiles = new HashSet<>();
        for (PathRoute lane : gate.getLanes()) {
            for (int index = 0; index < lane.getTileCount(); index++) {
                Point tile = lane.getTile(index);
                if (tile.distance(16, 9) <= 4) tiles.add(tile);
            }
        }
        return tiles.size();
    }

    private double play(boolean withCandidate, Mastery mastery) throws Exception {
        SpawnGroup group = new SpawnGroup(1, column, column == IMP ? 10 : 0, column.getInterval(), 0, 1, false);
        // These rankings were frozen on the untuned level-three companion and Warden.
        Modifier baseline = new Modifier() {
            @Override public int towerDamage(towerdefense.entity.tower.TowerType type, int damage) {
                return type == BALLISTA ? 52 : damage;
            }
        };
        World world = World.climb(WeaponFixture.field().getMap(), List.of(group), baseline,
                1, 10000, false, List.of(BALLISTA));
        world.getPlayer().earn(2000);
        install(world, 10);
        if (withCandidate) {
            Tower tower = install(world, 9);
            if (mastery != null) world.masterTower(tower, mastery);
        }
        world.addListener(this);
        if (column == SPIRE_WARDEN) {
            Enemy boss = SPIRE_WARDEN.spawn(world.getMap().getRoute(), 10, 6, 1, 1);
            boss.scale(4500.0 / SPIRE_WARDEN.getBaseHp(), 1);
            world.addEnemy(boss);
        }
        world.startNextWave();
        for (int tick = 0; tick < 60 * 120 && world.getState() == GameState.WAVE; tick++) {
            world.update(GameConfig.STEP);
        }
        assert world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER;
        return score;
    }

    private Tower install(World world, int col) throws Exception {
        Tower result = world.placeTower(BALLISTA, col, 4);
        world.upgradeTower(result);
        world.upgradeTower(result);
        return result;
    }

    /** Credits a fully defeated member of the measured column. */
    @Override
    public void onEnemyKilled(Enemy enemy) {
        if (column == IMP) score += enemy.getScoreGold();
        else if (enemy.isBoss()) score = 100;
    }

    /** Credits the fraction of maximum health removed before escape. */
    @Override
    public void onEnemyEscaped(Enemy enemy) {
        double fraction = 1 - enemy.getExactHp() / enemy.getExactMaxHp();
        if (column == IMP) score += enemy.getScoreGold() * fraction;
        else if (enemy.isBoss()) score = 100 * fraction;
    }

    /** Receives blast notifications while the reference world runs. */
    @Override
    public void onBlast(double x, double y) { }

    /** Receives clear notifications while the reference world runs. */
    @Override
    public void onWaveCleared(int wave) { }

    /** Receives the final battle state. */
    @Override
    public void onGameEnded(boolean victory) { }
}
