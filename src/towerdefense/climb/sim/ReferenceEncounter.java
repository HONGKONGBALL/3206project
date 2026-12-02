/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Scores a straight-lane fixture at death and gate-crossing events.
 */
package towerdefense.climb.sim;

import java.awt.Point;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.enemy.ClimbEnemy;
import towerdefense.climb.tower.ClimbAuras;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.*;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.map.*;

final class ReferenceEncounter implements GameListener {
    private static final GameMap MAP = lane();
    private final Form column;
    private final World world;
    private final PrintWriter ledger;
    private final String label;
    private final ClimbTower candidate;
    private double score;
    private boolean bossSettled;
    private int tick;

    ReferenceEncounter(ReferenceState state, Form column, PrintWriter ledger) throws GameException {
        this(state, column, ledger, Modifier.NONE);
    }

    ReferenceEncounter(ReferenceState state, Form column, PrintWriter ledger, Modifier rules) throws GameException {
        this.column = column;
        this.ledger = ledger;
        SpawnGroup group = new SpawnGroup(1, column, column.isBoss() ? 0 : 10, column.getInterval(), 0, 1, false);
        List<TowerType> unlocked = Arrays.stream(TowerType.values()).filter(TowerType::isClimbBase).toList();
        world = World.climb(MAP, List.of(group), rules, 1, Integer.MAX_VALUE, false, unlocked);
        world.getPlayer().earn(2000);
        ReferenceState.place(world, TowerType.BALLISTA, 10, 3);
        candidate = state == null ? null : (ClimbTower) state.install(world);
        label = candidate == null ? "COMPANION" : candidate.getType().name() + "/" + candidate.getLevel()
                + "/" + (candidate.getMastery() == null ? "-" : candidate.getMastery().name())
                + (candidate.isStandard() ? "/STANDARD" : "");
        world.addListener(this);
        if (column.isBoss()) {
            int floor = List.of(Form.ELDER_TREANT, Form.FROST_GIANT, Form.MAGMA_COLOSSUS,
                    Form.SPIRE_WARDEN).indexOf(column) * 3 + 3;
            if (column == Form.SPIRE_WARDEN) floor = 10;
            world.addEnemy(column.spawn(MAP.getRoute(), floor, floor == 10 ? 6 : 4, 1, 1));
        }
    }

    ClimbTower candidate() { return candidate; }

    double simulate() {
        world.startNextWave();
        while (world.getState() == GameState.WAVE && !bossSettled) {
            world.update(GameConfig.STEP);
            if (++tick > 60 * 180) throw new IllegalStateException("Encounter exceeded its time bound: " + label);
        }
        return score;
    }

    static GameMap lane() {
        TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLS];
        List<Point> road = new ArrayList<>();
        for (TileType[] row : tiles) Arrays.fill(row, TileType.GROUND);
        for (int col = 0; col < GameConfig.MAP_COLS; col++) {
            tiles[5][col] = TileType.PATH;
            road.add(new Point(col, 5));
        }
        tiles[5][0] = TileType.SPAWN;
        tiles[5][GameConfig.MAP_COLS - 1] = TileType.BASE;
        return new GameMap(tiles, List.of(new PathRoute(road)));
    }

    private void settle(Enemy enemy, boolean killed) {
        Form form = ((ClimbEnemy) enemy).getForm();
        if (column.isBoss() && form != column) return;
        double initial = enemy.getExactMaxHp() + enemy.getShieldCapacity();
        double left = enemy.getExactHp() + enemy.getShield();
        double fraction = killed ? 1 : Math.max(0, Math.min(1, (initial - left) / initial));
        Tower source = enemy.getKiller();
        int tithe = !column.isBoss() && killed && source != null && ClimbAuras.tithe(world, source)
                ? ClimbConfig.TITHE_GOLD : 0;
        double amount = fraction * (column.isBoss() ? 100 : form.getGold()) + tithe;
        score += amount;
        bossSettled = column.isBoss();
        if (ledger != null) ledger.println(label + "\t" + column + "\t" + tick + "\t" + enemy.getSpawnId()
                + "\t" + form + "\t" + (killed ? "KILL" : "ESCAPE") + "\t" + enemy.getExactMaxHp()
                + "\t" + enemy.getShieldCapacity() + "\t" + enemy.getExactHp() + "\t" + enemy.getShield()
                + "\t" + fraction + "\t" + tithe + "\t" + amount + "\t" + score
                + "\t" + BuildIdentity.LABEL + "\t" + BuildIdentity.MANIFEST);
    }

    /** Scores a kill after paying its bounty. */
    @Override public void onEnemyKilled(Enemy enemy) { settle(enemy, true); }
    /** Scores remaining health and shield at the gate. */
    @Override public void onEnemyEscaped(Enemy enemy) { settle(enemy, false); }
    /** Observes blast notifications. */
    @Override public void onBlast(double x, double y) { }
    /** Observes the wave ending. */
    @Override public void onWaveCleared(int wave) { }
    /** Observes battle settlement. */
    @Override public void onGameEnded(boolean victory) { }
}
