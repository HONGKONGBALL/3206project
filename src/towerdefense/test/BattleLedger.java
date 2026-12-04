/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Records fixed-step climb battle events for deterministic balance fixtures.
 */
package towerdefense.test;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import towerdefense.core.GameListener;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;

/** A tab-separated, event-level transcript using tile coordinates and a floor-local clock. */
public final class BattleLedger implements GameListener {
    private final World world;
    private final PrintWriter out;
    private final Map<Enemy, Double> shields = new HashMap<>();
    private final Map<Enemy, Double> health = new HashMap<>();
    private final Map<Enemy, Boolean> solid = new HashMap<>();
    private final Map<Enemy, Set<Integer>> ranges = new HashMap<>();
    private final Set<Enemy> secondPhase = new HashSet<>();
    private long tick;
    private int killIncome;
    private int waveIncome;
    private boolean mainWarden;

    private int refunds;

    int refunds() { return refunds; }

    /** Records the sale receipt and credited wallet. */
    @Override public void onTowerSold(Tower tower, int refund) {
        refunds += refund;
        event("sale", source(tower) + " refund=" + refund);
    }

    int killIncome() { return killIncome; }
    int waveIncome() { return waveIncome; }
    boolean wardenDiedOnMainRoute() { return mainWarden; }

    /** Starts observing before any fixtures or player inputs are applied to this floor. */
    public BattleLedger(World world, PrintWriter out) {
        this.world = world;
        this.out = out;
        out.println("tick\twave\tevent\tdetail\tgold\tlives");
        world.addListener(this);
    }

    /** Records the action and current wallet at the point called. */
    public void input(String detail) { event("input", detail); }

    private void event(String kind, String detail) {
        out.println(tick + "\t" + world.getCurrentWave() + "\t" + kind + "\t" + detail + "\t"
                + world.getPlayer().getGold() + "\t" + world.getPlayer().getLives());
    }

    private static String actor(Enemy e) {
        return "id=" + e.getSpawnId() + " x=" + (e.getX() - .5) + " y=" + (e.getY() - .5)
                + " hp=" + e.getExactHp() + " shield=" + e.getShield();
    }

    private static String source(Tower t) {
        return t == null ? "source=world" : "source=" + t.getCreationId() + ":" + t.getType()
                + "@" + t.getCol() + "," + t.getRow();
    }

    /** Records fresh scheduled enemies, splits and summons. */
    @Override public void onEnemySpawned(Enemy e) {
        event("spawn", actor(e) + " type=" + e.getClass().getSimpleName() + " lane="
                + world.getMap().getLanes().indexOf(e.getRoute()) + " champion=" + e.isChampion()
                + " summoned=" + e.isSummoned());
        ranges.put(e, new HashSet<>());
        sample(e);
    }

    private void sample(Enemy e) {
        Double oldHp = health.put(e, e.getExactHp());
        Double oldShield = shields.put(e, e.getShield());
        Boolean wasSolid = solid.put(e, e.isTargetable());
        if (oldHp != null && e.getExactHp() > oldHp) event("heal", actor(e));
        if (oldShield != null && e.getShield() > oldShield) event("refill", actor(e));
        if (wasSolid != null && wasSolid != e.isTargetable()) event(e.isTargetable() ? "solid" : "phased", actor(e));
        Set<Integer> inside = ranges.get(e);
        for (Tower tower : world.getTowers()) {
            double gap = Math.hypot(e.getX() - tower.getX(), e.getY() - tower.getY());
            boolean covers = gap >= tower.getType().stats().minimum() && gap <= tower.getRange();
            if (covers ? inside.add(tower.getCreationId()) : inside.remove(tower.getCreationId()))
                event(covers ? "enter" : "exit", actor(e) + " " + source(tower));
        }
    }

    /** Records the settled position, health and ranges before the next step. */
    @Override public void afterStep() {
        for (Enemy e : world.getEnemies()) if (e.isAlive()) sample(e);
        tick++;
    }

    /** Records the selected target on the firing tick. */
    @Override public void onTowerFired(Tower t, Enemy e) { event("shot", source(t) + " " + actor(e)); }

    /** Records post-impact pools, credited source and Warden transition. */
    @Override public void onEnemyDamaged(Enemy e, Tower t, double hpLost) {
        Double previous = health.put(e, e.getExactHp());
        double before = e.getExactHp() + hpLost;
        if (previous != null && before > previous + 1e-9)
            event("heal", "id=" + e.getSpawnId() + " hpBeforeImpact=" + before);
        shields.put(e, e.getShield());
        event("impact", source(t) + " " + actor(e) + " hpLost=" + hpLost);
        if (e.endsRunAtGate() && e.getExactHp() <= e.getExactMaxHp() / 2 && secondPhase.add(e))
            event("warden-phase-two", actor(e));
    }

    /** Records landing coordinates for blasts. */
    @Override public void onBlast(double x, double y) { event("blast", "x=" + (x-.5) + " y=" + (y-.5)); }
    /** Records the paid bounty and exact death position. */
    @Override public void onEnemyKilled(Enemy e) {
        killIncome += e.getReward();
        if (e.endsRunAtGate() && e.getRoute() == world.getMap().getRoute()) mainWarden = true;
        event("death", actor(e) + " " + source(e.getKiller()));
    }
    /** Records the gate crossing after the life charge. */
    @Override public void onEnemyEscaped(Enemy e) { event("escape", actor(e)); }
    /** Records the wallet after the wave award. */
    @Override public void onWaveCleared(int wave) {
        waveIncome += world.getLastWaveBonus();
        event("clear", "wave=" + wave + " bonus=" + world.getLastWaveBonus());
    }
    /** Records the terminal result. */
    @Override public void onGameEnded(boolean won) { event("result", won ? "victory" : "defeat"); }
}
