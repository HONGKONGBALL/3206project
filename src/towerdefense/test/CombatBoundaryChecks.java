/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks fractional hits, aura expiry, poison eligibility and held-clock commands.
 */
package towerdefense.test;

import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.*;
import towerdefense.climb.tower.*;
import towerdefense.core.*;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.*;
import towerdefense.entity.tower.*;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;

/** Boundary cases observed across real attack, movement and command phases. */
final class CombatBoundaryChecks {
    private CombatBoundaryChecks() { }

    static void run() throws Exception {
        arc(); residues(); rime(); pause(); venom(); chain(); drums();
    }

    private static void arc() {
        World w = BattleRevisionChecks.board(List.of(), Relic.WHETSTONE.newModifier());
        Probe victim = new Probe(w, 45, 0, 0);
        ClimbWeapons.fire(tower(w, ARC_BLIGHT, null), victim, w);
        assert !victim.isAlive() && w.getStats().getKills() == 1;
        near(victim.getStatus().getPoisonLeft(), 0);
        assert !victim.getStatus().consumeFirstHit();
        System.out.println("C94 PASS");
    }

    private static void residues(int patchRate) {
        for (boolean shield : List.of(false, true)) {
            World w = field();
            double length = w.getMap().getRoute().getLength();
            Probe probe = new Probe(w, shield ? 100 : patchRate, 1, shield ? 0 : length - 1 + 1e-8);
            if (shield) probe.giveShield(patchRate);
            w.getFireField().add(probe.getX(), probe.getY(), 2, 1, patchRate, null);
            int wallet = w.getPlayer().getGold();
            w.update(59 * GameConfig.STEP);
            near(shield ? probe.getShield() : probe.getExactHp(), patchRate * GameConfig.STEP);
            w.update(GameConfig.STEP);
            assert w.getStats().getEscaped() == 0 && w.getStats().getKills() == (shield ? 0 : 1);
            assert w.getPlayer().getGold() == wallet + (shield ? 0 : 4);
            assert probe.getExactHp() == (shield ? 100 : 0) && probe.getShield() == 0;
        }
    }

    private static void residues() {
        residues(12);
        if (!Boolean.getBoolean("climb.baseline")) residues(24);
        System.out.println("C95 PASS");
    }

    private static void rime() throws Exception {
        for (String end : List.of("sold", "frozen", "moved")) {
            World w = BattleRevisionChecks.board(List.of(), Relic.GIANTS_RIME.newModifier());
            Tower beacon = w.placeTower(CHILL_BEACON, 0, 5);
            Probe target = new Probe(w, 100, 1, 1);
            target.park = true;
            if (end.equals("frozen")) {
                Enemy giant = Form.FROST_GIANT.spawn(w.getMap().getRoute(), 6, 4, 1, 0);
                w.addEnemy(giant);
                w.update(420 * GameConfig.STEP);
            } else w.update(GameConfig.STEP);
            near(target.speed, .75);
            if (end.equals("sold")) w.sellTower(beacon);
            if (end.equals("moved")) target.position(5);
            for (int t = 0; t <= 30; t++) {
                w.update(GameConfig.STEP);
                near(target.speed, t < 30 ? .75 : 1);
                if (end.equals("frozen")) assert beacon.isFrozen();
            }
        }
        World w = BattleRevisionChecks.board(List.of(), Relic.GIANTS_RIME.newModifier());
        Tower first = w.placeTower(CHILL_BEACON, 0, 5);
        w.placeTower(CHILL_BEACON, 1, 5);
        w.upgradeTower(first);
        Enemy boss = Form.SPIRE_WARDEN.spawn(w.getMap().getRoute(), 10, 6, 1, 1);
        w.addEnemy(boss);
        w.update(GameConfig.STEP);
        w.sellTower(first);
        w.update(GameConfig.STEP);
        near(boss.getCurrentSpeed(), .45 * .68);
        w.damageEnemy(boss, boss.getExactMaxHp()/2 - 1, DamageKind.BYPASS_ARMOR, null);
        w.placeTower(TESLA_COIL, 0, 4);
        w.startNextWave();
        near(boss.getExactHp(), boss.getExactMaxHp()/2 + 1);
        double before = boss.getDistanceTravelled();
        w.update(GameConfig.STEP);
        near(boss.getDistanceTravelled() - before, .45 * 1.5 * GameConfig.STEP);
        System.out.println("C96 PASS");
    }

    private static void pause() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
        World w = run.enterDoor(0);
        RunCommands commands = run.getCommands();
        int wallet = w.getPlayer().getGold(), size = commands.getHistory().size();
        double countdown = w.getSecondsToNextWave();
        List<String> result = new ArrayList<>();
        commands.enqueue(CommandAction.PAUSE, result::add);
        commands.enqueue(CommandAction.BUILD, result::add, "BALLISTA", "0", "2");
        commands.enqueue(CommandAction.CALL, result::add);
        commands.enqueue(CommandAction.SPEED, result::add);
        commands.enqueue(CommandAction.PAUSE, message -> {
            result.add(message);
            assert countdown == w.getSecondsToNextWave();
            assert w.getTowerAt(0,2) == null && w.getPlayer().getGold() == wallet;
            assert w.getCurrentWave() == 0 && w.getState() == GameState.BUILD && commands.getTick() == 0;
        });
        w.update(GameConfig.STEP);
        assert commands.getHistory().size() == size + 2 && commands.getSpeedMultiplier() == 1;
        assert result.stream().map(String::isEmpty).toList().equals(List.of(true,false,false,false,true));
        for (int i = size; i < size + 2; i++) assert commands.getHistory().get(i).getAction() == CommandAction.PAUSE;
        System.out.println("C97 PASS");
    }

    private static void venom() throws Exception {
        for (boolean standard : List.of(false,true)) {
            for (int mode = 0; mode < (standard ? 4 : 1); mode++) {
                for (boolean replaceable : List.of(false,true)) {
                    World w = BattleRevisionChecks.activeBoard();
                    ClimbTower spire = standard ? (ClimbTower) w.fuseTowers(
                            BattleRevisionChecks.max(w, VENOM_SPIRE, 0, 5),
                            BattleRevisionChecks.max(w, WAR_BANNER, 1, 5))
                            : (ClimbTower) w.placeTower(VENOM_SPIRE, 0, 5);
                    Enemy strong = target(w, 1);
                    boolean baseline = Boolean.getBoolean("climb.baseline");
                    double baseRate = standard ? (baseline ? 17 : 22) : (baseline ? 8 : 12);
                    strong.getStatus().poison(baseRate * (standard ? 1.25 : 1.5), .2, standard, null);
                    Enemy equal = target(w, replaceable ? 2 : 10);
                    equal.getStatus().poison(baseRate, .4, false, null);
                    for (int n = 0; n < mode; n++) spire.cycleTargeting();
                    spire.update(GameConfig.STEP, w);
                    near(strong.getStatus().getPoisonLeft(), .2);
                    near(equal.getStatus().getPoisonLeft(), replaceable ? 4 : .4);
                    assert (spire.getCooldownTicks() > 0) == replaceable;
                }
            }
        }
        System.out.println("C98 PASS");
    }

    private static void chain() throws Exception {
        for (boolean brittle : List.of(false,true)) {
            ModifierSet rules = new ModifierSet(List.of(Relic.GLASS_SPIRE.newModifier(),
                    Relic.WHETSTONE.newModifier(), Relic.CHAIN_REACTION.newModifier()));
            World w = BattleRevisionChecks.board(List.of(), rules);
            w.getPlayer().earn(500);
            Enemy victim = Form.RAIDER.spawn(w.getMap().getRoute(), 1, 1, 1, 0);
            Enemy goblin = Form.GOBLIN.spawn(w.getMap().getRoute(), 3, 4, 1, 0);
            w.addEnemy(victim); w.addEnemy(goblin);
            if (brittle) {
                Tower beacon = BattleRevisionChecks.max(w, CHILL_BEACON, 0, 5);
                w.masterTower(beacon, Mastery.BRITTLE);
                ClimbAuras.evaluate(w);
            }
            w.strike(goblin, 300, DamageKind.HIT, tower(w, BALLISTA, null));
            near(lost(victim), brittle ? 12.88 : 9.2);
            assert victim.getStatus().consumeFirstHit();
        }
        System.out.println("C99 PASS");
    }

    private static void drums() throws Exception {
        ClimbRun run;
        World w = null;
        for (int seed = 0; w == null; seed++) {
            run = new ClimbRun(Difficulty.KNIGHT, seed);
            for (int i = 0; i < run.getDoors().size(); i++)
                if (run.getDoors().get(i).getOmen() == Omen.FOG) w = run.enterDoor(i);
        }
        w = BattleRevisionChecks.board(List.of(), w.getModifier());
        w.getPlayer().earn(1500);
        for (int i = 0; i < 2; i++) w.masterTower(BattleRevisionChecks.max(w, WAR_BANNER, i, 4+i), Mastery.WAR_DRUMS);
        Tower receiver = w.placeTower(BALLISTA, 0, 5);
        Tower diagonal = w.placeTower(BALLISTA, 2, 6);
        ClimbAuras.evaluate(w);
        near(receiver.getRange(), 4 * .85);
        near(diagonal.getRange(), 3.5 * .85);
        for (Tower t : w.getTowers()) if (t.getType() == WAR_BANNER) near(t.getRange(), Math.sqrt(2)*.85);
        System.out.println("C100 PASS");
    }

    private static final class Probe extends Enemy {
        private double speed;
        private boolean park;

        Probe(World world, int hp, double speed, double distance) {
            super(world.getMap().getRoute(), hp, speed, 4, 1, Sprite.GOBLIN);
            startAt(distance);
            world.addEnemy(this);
        }
        void giveShield(double capacity) { setShield(capacity); }
        void position(double distance) { startAt(distance); }

        /** Captures the speed used in movement and optionally restores the sample position. */
        @Override public void finishStep(double dt, World world) {
            speed = getCurrentSpeed();
            double original = getDistanceTravelled();
            super.finishStep(dt, world);
            if (park) startAt(original);
        }
    }
}
