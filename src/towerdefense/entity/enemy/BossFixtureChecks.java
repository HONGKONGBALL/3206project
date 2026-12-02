/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies split-family admission and the Frost Giant's pulse boundary.
 */
package towerdefense.entity.enemy;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.enemy.ClimbEnemy;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.core.*;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Controlled pre-pulse lane positions and real combat admissions for the two boss fixtures. */
public final class BossFixtureChecks implements GameListener {
    private final PrintWriter out;
    private final List<Enemy> admitted = new ArrayList<>();
    private World world;
    private int tick;
    private double deathPosition;
    private double familyHp;

    private BossFixtureChecks(PrintWriter out) { this.out = out; }

    /** Runs both fixed states and publishes the admission, pulse and thaw records. */
    public static void main(String[] args) throws Exception {
        try (PrintWriter out = new PrintWriter(new File(args[0]), StandardCharsets.UTF_8)) {
            run(out);
        }
    }

    /** Checks each encounter through the game and writes its measurements to the supplied ledger. */
    public static void run(PrintWriter out) throws Exception {
        BossFixtureChecks checks = new BossFixtureChecks(out);
        checks.splitFamily();
        checks.giant();
    }

    private void splitFamily() throws Exception {
        GameMap map = map("lava_switchback");
        world = World.climb(map, List.of(new SpawnGroup(1, Form.IMP, 0, 1, 0, 9, false)),
                Modifier.NONE, 9, 20, false, List.of());
        world.addListener(this);
        Enemy parent = Form.MAGMA_COLOSSUS.spawn(map.getRoute(), 9, 4, 1, 1);
        parent.startAt(6);
        world.startNextWave();
        world.addEnemy(parent);
        if (parent.getExactMaxHp() != 4800) throw new AssertionError("Colossus initial HP.");
        kill(parent);
        tick = 1;
        world.update(GameConfig.STEP);
        if (admitted.size() != 3) throw new AssertionError("Expected two Blobs on the next tick.");
        kill(admitted.get(1));
        kill(admitted.get(2));
        tick = 2;
        world.update(GameConfig.STEP);
        if (admitted.size() != 7 || familyHp != 9760) throw new AssertionError("Split family HP: " + familyHp);
        out.println("colossus-family-total\t" + familyHp);
    }

    private void kill(Enemy enemy) {
        deathPosition = enemy.getDistanceTravelled();
        world.damageEnemy(enemy, 100000);
    }

    /** Checks the original pre-movement position, lane and inherited health at each birth. */
    @Override public void onEnemySpawned(Enemy enemy) {
        admitted.add(enemy);
        Form form = ((ClimbEnemy)enemy).getForm();
        if (tick == 1 && (form != Form.MAGMA_BLOB || enemy.getExactMaxHp() != 1488)
                || tick == 2 && (form != Form.BLOBLING || enemy.getExactMaxHp() != 496)
                || tick > 0 && (enemy.getDistanceTravelled() != deathPosition || enemy.getRoute() != world.getMap().getRoute()))
            throw new AssertionError("Unexpected split on tick " + tick);
        familyHp += enemy.getExactMaxHp();
        out.println("admit\t" + tick + "\t" + enemy.getSpawnId() + "\t" + form + "\t"
                + enemy.getExactMaxHp() + "\tlane=0\tdistance=" + enemy.getDistanceTravelled()
                + "\tx=" + (enemy.getX() - .5) + "\ty=" + (enemy.getY() - .5));
    }

    private void giant() throws Exception {
        GameMap map = map("frozen_lake");
        boolean[] observed = new boolean[2];
        Modifier observation = new Modifier() {
            /** Samples the two Standards during the actual aura evaluation. */
            @Override public double attackSpeedBonus(Tower source, World board, double bonus) {
                if (source.getCol() == 11 && source.getRow() == 3) observed[0] = source.canProjectAura();
                if (source.getCol() == 10 && source.getRow() == 2) observed[1] = source.canProjectAura();
                return bonus;
            }
        };
        world = World.climb(map, List.of(new SpawnGroup(1, Form.FROST_GIANT, 0, 1, 0, 6, false)),
                observation, 6, 20, false, List.of(TowerType.BALLISTA, TowerType.WAR_BANNER));
        world.getPlayer().earn(3000);
        ClimbTower inside = standard(11, 3, 12, 3);
        ClimbTower outside = standard(10, 2, 11, 2);
        Tower receiver = world.placeTower(TowerType.BALLISTA, 12, 3);
        Enemy giant = Form.FROST_GIANT.spawn(map.getRoute(), 6, 4, 1, 1);
        world.startNextWave();
        world.addEnemy(giant);
        for (int i = 0; i < 419; i++) world.update(GameConfig.STEP);
        giant.startAt(12.5 - giant.getSpeed() * GameConfig.STEP);
        world.update(GameConfig.STEP);
        giant.startAt(12.5);
        double near = Math.hypot(inside.getX() - giant.getX(), inside.getY() - giant.getY());
        double far = Math.hypot(outside.getX() - giant.getX(), outside.getY() - giant.getY());
        if (near != 2.5 || far != Math.sqrt(7.25)) throw new AssertionError("Pulse geometry.");
        int clock = inside.getCooldownTicks();
        if (clock == 0) throw new AssertionError("A running cooldown is required.");
        out.println("pulse-origin\t420\tlane=0\tx=12.5\ty=1\tnear=" + near + "\tfar=" + far);
        for (int i = 420; i <= 570; i++) {
            int beforeFar = outside.getCooldownTicks();
            world.update(GameConfig.STEP);
            boolean held = i < 570;
            if (inside.getCooldownTicks() != (held ? clock : clock - 1)
                    || inside.getFrozenTicks() != Math.max(0, 569 - i)
                    || Math.abs(receiver.getInterval() - (held ? 1.1 : 1.1 / 1.3)) > 1e-9
                    || observed[0] == held || !observed[1] || outside.isFrozen() || !outside.canProjectAura()
                    || beforeFar > 0 && outside.getCooldownTicks() != beforeFar - 1)
                throw new AssertionError("Pulse clock at " + i);
            if (i == 420 || i == 569 || i == 570) {
                out.println("resolved-tick\t" + i + "\tnear-frozen-during-step=" + held
                        + "\tnear-remaining-after-step=" + inside.getFrozenTicks() + "\tnear-cooldown=" + inside.getCooldownTicks()
                        + "\tnear-projects-during-step=" + observed[0] + "\tfar-frozen=" + outside.isFrozen()
                        + "\tnear-receiver-interval=" + receiver.getInterval() + "\tfar-cooldown=" + outside.getCooldownTicks() + "\tfar-projects=" + outside.canProjectAura());
            }
        }
    }

    private ClimbTower standard(int x, int y, int bx, int by) throws Exception {
        Tower carrier = world.placeTower(TowerType.BALLISTA, x, y);
        Tower banner = world.placeTower(TowerType.WAR_BANNER, bx, by);
        for (Tower tower : List.of(carrier,banner)) {
            world.upgradeTower(tower);
            world.upgradeTower(tower);
        }
        return (ClimbTower)world.fuseTowers(carrier,banner);
    }

    private static GameMap map(String name) throws Exception {
        return MapLoader.loadClimb(new File("data/maps/climb/" + name + ".txt"));
    }

    /** Records death before the next admission. */
    @Override public void onEnemyKilled(Enemy enemy) {
        out.println("death\t" + tick + "\t" + enemy.getSpawnId() + "\tdistance=" + enemy.getDistanceTravelled());
    }
    /** Receives gate events. */
    @Override public void onEnemyEscaped(Enemy e) { }
    /** Receives blast events. */
    @Override public void onBlast(double x,double y) { }
    /** Receives wave clear events. */
    @Override public void onWaveCleared(int wave) { }
    /** Receives terminal events. */
    @Override public void onGameEnded(boolean victory) { }
}
