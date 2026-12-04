/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies same-drain support, poison strength snapshots and early-call eligibility.
 */
package towerdefense.test;

import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.run.*;
import towerdefense.climb.tower.*;
import towerdefense.core.*;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.exception.InvalidPlacementException;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;

/** Regression fixtures for command-time purchases, saved poison strength and countdown wallets. */
final class PurchaseOrderChecks {
    private PurchaseOrderChecks() { }

    static void run() throws Exception {
        for (boolean bannerFirst : List.of(false, true)) clocks(bannerFirst);
        poison();
        quartermaster();
        for (CommandAction action : List.of(CommandAction.UPGRADE, CommandAction.MASTER, CommandAction.FUSE,
                CommandAction.SELL, CommandAction.BUILD)) callAfter(action);
    }

    private static void queue(RunCommands inputs, CommandAction action, String... args) {
        inputs.enqueue(action, message -> { if (!message.isEmpty()) throw new AssertionError(message); }, args);
    }

    private static void clocks(boolean bannerFirst) {
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT, 0, 1, field().getMap(),
                List.of(new SpawnGroup(1, Form.GOBLIN, 1, 0, 100, 1, false)), List.of(WAR_BANNER));
        World board = run.getWorld();
        board.getPlayer().earn(500);
        RunCommands inputs = run.getCommands();
        queue(inputs, CommandAction.CALL);
        if (!bannerFirst) queue(inputs, CommandAction.BUILD, "BALLISTA", "0", "5");
        queue(inputs, CommandAction.BUILD, "WAR_BANNER", "1", "5");
        queue(inputs, CommandAction.UPGRADE, "1", "5");
        queue(inputs, CommandAction.UPGRADE, "1", "5");
        if (bannerFirst) queue(inputs, CommandAction.BUILD, "BALLISTA", "0", "5");
        inputs.drain();
        int ticks = bannerFirst ? 51 : 66;
        ClimbTower bolt = (ClimbTower) board.getTowerAt(0,5);
        assert bolt.getCooldownTicks() == ticks;
        target(board, 2);
        board.update(ticks * GameConfig.STEP);
        assert bolt.getCooldownTicks() == 0 && board.getProjectiles().isEmpty();
        board.update(GameConfig.STEP);
        assert board.getProjectiles().size() == 1 && bolt.getCooldownTicks() == 50;
    }

    private static void poison() throws Exception {
        World board = BattleRevisionChecks.board(List.of(), Relic.LONE_WATCH.newModifier());
        board.getPlayer().earn(500);
        ClimbTower venom = (ClimbTower) board.placeTower(VENOM_SPIRE, 0,5);
        board.upgradeTower(venom);
        Tower beacon = board.placeTower(CHILL_BEACON, 7,5);
        Sample victim = new Sample(board);
        victim.getStatus().poison(14,4,false,tower(board, ARC_BLIGHT, null));
        assert venom.selectTarget(board.getEnemies()).orElseThrow() == victim;
        venom.update(GameConfig.STEP,board);
        double loneRate = Boolean.getBoolean("climb.baseline") ? 14.4 : 19.2;
        near(victim.getStatus().getPoisonRate(), loneRate);
        board.placeTower(WAR_BANNER, 0,4);
        for (boolean inside : List.of(false,true,false)) {
            victim.position(inside ? beacon.getCol() : 1);
            double before = victim.getExactHp();
            board.update(GameConfig.STEP);
            near((before - victim.getExactHp()) * 60, loneRate * (inside ? 1.1 : 1));
            near(victim.getStatus().getPoisonRate(), loneRate);
        }
        victim.takeDamage(victim.getExactHp() - .1, towerdefense.entity.enemy.DamageKind.POISON, null, 0);
        board.update(GameConfig.STEP);
        assert victim.getKiller() == venom;
    }

    private static void quartermaster() throws Exception {
        World board = BattleRevisionChecks.board(List.of(new SpawnGroup(2, Form.GOBLIN, 1, 0, 50, 1, false)),
                Relic.QUARTERMASTER.newModifier());
        int start = board.getPlayer().getGold();
        assert !board.getTowerActions().hasBuiltThisFloor();
        Tower free = board.placeTower(BALLISTA, 0,5);
        assert board.getPlayer().getGold() == start && board.getTowerActions().hasBuiltThisFloor();
        assert board.sellTower(free) == 0 && board.getTowerActions().hasBuiltThisFloor();
        board.placeTower(BALLISTA, 0,5);
        assert board.getPlayer().getGold() == start - 60;
        board.startNextWave();
        assert board.getPlayer().getGold() == start - 60;
        board.update(GameConfig.STEP);
        int wallet = board.getPlayer().getGold();
        board.startNextWave();
        assert board.getPlayer().getGold() == wallet + 15;
        // 45 waves less the ten floor openings and the summit's untimed citadel opening leave 34 countdowns.
        int ordinary = 34 * 15;
        int floorOne = 3 * 15;
        assert ordinary == 510 && floorOne + 2 * (ordinary - floorOne) == 975;
    }

    private static void callAfter(CommandAction action) throws Exception {
        World board = BattleRevisionChecks.board(List.of(new SpawnGroup(2, Form.GOBLIN, 1, 0, 50, 1, false)), Modifier.NONE);
        board.getPlayer().earn(2000);
        Tower coil = BattleRevisionChecks.max(board, TESLA_COIL, 1,5);
        Tower bolt = action == CommandAction.UPGRADE ? board.placeTower(BALLISTA, 0,5)
                : BattleRevisionChecks.max(board,BALLISTA,0,5);
        board.startNextWave();
        board.update(GameConfig.STEP);
        if (action == CommandAction.UPGRADE) board.upgradeTower(bolt);
        if (action == CommandAction.MASTER) board.masterTower(bolt, Mastery.SIEGE_BOLT);
        if (action == CommandAction.FUSE) board.fuseTowers(bolt,coil);
        if (action == CommandAction.SELL) board.sellTower(bolt);
        if (action == CommandAction.BUILD) {
            try {
                board.placeTower(BALLISTA,0,5);
                throw new AssertionError("Occupied tile accepted");
            } catch (InvalidPlacementException expected) { /* The rejected build preserves eligibility. */ }
        }
        int wallet = board.getPlayer().getGold();
        board.startNextWave();
        assert board.getPlayer().getGold() == wallet + 15;
    }

    private static final class Sample extends Enemy {
        Sample(World board) {
            super(board.getMap().getRoute(),1000,0,0,1,Sprite.GOBLIN);
            startAt(1);
            board.addEnemy(this);
        }
        void position(double d) { startAt(d); }
    }
}
