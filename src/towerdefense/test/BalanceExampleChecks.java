/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Reproduces the opening, summit and purchase-ranking examples.
 */
package towerdefense.test;

import static towerdefense.climb.ClimbConfig.Form.*;
import static towerdefense.entity.tower.TowerType.*;
import static towerdefense.test.WeaponFixture.*;
import java.io.File;
import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.WaveGenerator;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.ClimbTowerConfig;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.tower.ClimbWeapons;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Arithmetic fixtures for the reference maps and example purchases. */
final class BalanceExampleChecks {
    private BalanceExampleChecks() { }

    static void run() throws Exception {
        opening();
        beaconDamage();
        summitGold();
        GameMap gate = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        bossStats();
        BalanceRankChecks.run(gate);
        ranking();
        WardenPlacementChecks.run(gate);
    }

    private static void beaconDamage() throws Exception {
        World world = BattleRevisionChecks.activeBoard();
        ClimbTower gun = (ClimbTower) BattleRevisionChecks.max(world, BALLISTA, 0, 4);
        world.placeTower(CHILL_BEACON, 1, 4);
        Enemy shield = SHIELDBEARER.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        Enemy raider = RAIDER.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        world.addEnemy(shield);
        world.addEnemy(raider);
        world.startNextWave();
        for (int tick = 0; tick < 12 && shield.getShield() == 120; tick++) world.update(GameConfig.STEP);
        double bolt = ClimbTowerConfig.bolt(3);
        double exposure = 1 + ClimbTowerConfig.exposure(1);
        near(shield.getShield(), Math.max(0, ClimbConfig.SHIELD_HP - bolt * exposure));
        near(lost(shield), 0);
        near(lost(raider), (bolt - ClimbConfig.RAIDER_ARMOR) * exposure);
    }

    private static void opening() throws Exception {
        World world = field();
        ClimbTower gun = tower(world, BALLISTA, null);
        Enemy goblin = GOBLIN.spawn(world.getMap().getRoute(), 1, 1, 1, 0);
        world.addEnemy(goblin);
        near(Math.round(4 * 26 / gun.getInterval() * 100) / 100.0, 94.55);
        near(goblin.getExactMaxHp() / GOBLIN.getInterval(), 68.75);
        for (int shot = 1; shot <= 3; shot++) {
            world.strike(goblin, 26, DamageKind.HIT, gun);
            assert goblin.isAlive() == (shot < 3);
        }
        Enemy shield = SHIELDBEARER.spawn(world.getMap().getRoute(), 5, 5, 1, 0);
        world.addEnemy(shield);
        near(shield.getShield(), 262);
        near(shield.getExactHp(), 568);
        for (int shot = 1; shot <= 16; shot++) {
            world.strike(shield, 52, DamageKind.HIT, gun);
            assert shield.isAlive() == (shot < 16);
        }
        World calibrated = BattleRevisionChecks.activeBoard();
        BattleRevisionChecks.max(calibrated, BALLISTA, 0, 4);
        Enemy bearer = SHIELDBEARER.spawn(calibrated.getMap().getRoute(), 5, 5, 1, 0);
        calibrated.addEnemy(bearer);
        calibrated.startNextWave();
        int bolt = ClimbTowerConfig.bolt(3);
        int required = (int)Math.ceil((bearer.getExactHp() + bearer.getShield()) / bolt);
        int impacts = 0;
        for (int tick = 0; bearer.isAlive() && tick < 100 * required; tick++) {
            double before = bearer.getExactHp() + bearer.getShield();
            calibrated.update(GameConfig.STEP);
            double after = bearer.getExactHp() + bearer.getShield();
            if (after != before) {
                impacts++;
                near(before - after, Math.min(bolt, before));
            }
        }
        assert impacts == required && !bearer.isAlive();
        System.out.println("C86 PASS");
    }

    private static void summitGold() {
        int[][] counts = {{20, 30}, {16, 5}, {6, 16, 1}, {9, 11}, {6, 9, 8}, {90, 7, 1}};
        int[] bounties = {120, 141, 180, 218, 246, 390};
        List<SpawnGroup> groups = WaveGenerator.generate(10, 6, Act.SUMMIT, 1, false, new Random(0));
        int total = 0, clear = 0;
        for (int wave = 1; wave <= 6; wave++) {
            int payout = 0, index = 0;
            for (SpawnGroup group : groups) {
                if (group.getWave() == wave) {
                    Form form = (Form) group.getType();
                    assert group.getCount() == counts[wave - 1][index++];
                    int gold = form.getGold() + (form == MAGMA_BLOB ? 2 * BLOBLING.getGold() : 0);
                    payout += group.getCount() * gold;
                }
            }
            assert index == counts[wave - 1].length && payout == bounties[wave - 1];
            if (wave < 6) {
                total += payout;
                clear += 25 + 5 * wave;
            }
        }
        assert total == 905 && clear == 200;
        Enemy imp = IMP.spawn(lane(5, false), 10, 6, 1, 1);
        Enemy ghost = WRAITH.spawn(lane(5, false), 10, 6, 1, 1);
        near(imp.getExactMaxHp(), 75);
        near(ghost.getExactMaxHp(), 475);
        System.out.println("C87 PASS");
    }

    static World summitKit(GameMap gate, Modifier observer) throws Exception {
        SpawnGroup empty = new SpawnGroup(1, SPIRE_WARDEN, 0, 1, 0, 10, false);
        World world = World.climb(gate, List.of(empty), observer, 10, 20, false,
                List.of(BALLISTA, TESLA_COIL, CHILL_BEACON, BOMBARD, VENOM_SPIRE, WAR_BANNER));
        int funds = 1615 - world.getPlayer().getGold();
        if (funds >= 0) world.getPlayer().earn(funds);
        else world.getPlayer().spend(-funds);
        // Both rails cover the inner junction. The other three towers have distinct ledger columns.
        for (int column : List.of(11, 14)) {
            Tower a = max(world, BALLISTA, column, 9);
            Tower b = column == 11 ? max(world, TESLA_COIL, 11, 10) : max(world, TESLA_COIL, 15, 9);
            Tower rail = world.fuseTowers(a, b);
            assert world.getTowerActions().getPaid(rail) == 465;
        }
        Tower beacon = max(world, CHILL_BEACON, 16, 9);
        world.masterTower(beacon, Mastery.BRITTLE);
        int beaconInvestment = CHILL_BEACON.getCost() + CHILL_BEACON.stats().upgrade(1)
                + CHILL_BEACON.stats().upgrade(2) + Mastery.BRITTLE.getCost();
        assert world.getTowerActions().getPaid(beacon) == beaconInvestment;
        Tower venom = max(world, VENOM_SPIRE, 9, 8);
        int venomInvestment = VENOM_SPIRE.getCost() + VENOM_SPIRE.stats().upgrade(1) + VENOM_SPIRE.stats().upgrade(2);
        assert world.getTowerActions().getPaid(venom) == venomInvestment;
        world.placeTower(BALLISTA, 13, 14);
        assert world.getPlayer().getGold() == 1615 - 930 - beaconInvestment - venomInvestment - 60;
        return world;
    }

    private static Tower max(World world, TowerType type, int col, int row) throws Exception {
        Tower result = world.placeTower(type, col, row);
        world.upgradeTower(result);
        world.upgradeTower(result);
        return result;
    }

    private static void bossStats() {
        for (boolean brittle : List.of(false, true)) {
            World world = field();
            Enemy boss = SPIRE_WARDEN.spawn(world.getMap().getRoute(), 10, 6, 1, 1);
            world.addEnemy(boss);
            if (brittle) {
                boss.getStatus().projectSlow(.60, 120);
                boss.getStatus().expose(.40, 2);
            }
            near(Math.round(100 / boss.getCurrentSpeed()) / 100.0, brittle ? 3.70 : 2.22);
            ClimbTower venom = tower(world, VENOM_SPIRE, null);
            venom.upgrade();
            venom.upgrade();
            ClimbWeapons.fire(venom, boss, world);
            world.update(1);
            near(lost(boss), (Boolean.getBoolean("climb.baseline") ? 17 : 22) * (brittle ? 1.4 : 1));
            world.damageEnemy(boss, boss.getExactMaxHp()/2, DamageKind.BYPASS_ARMOR, null);
            near(Math.round(100 / boss.getCurrentSpeed()) / 100.0, 1.48);
        }
        System.out.println("C88 PASS");
    }

    private static void ranking() {
        int fee = Mastery.SIEGE_BOLT.getCost();
        assert fee == (Boolean.getBoolean("climb.baseline") ? 90 : 45) && fee == Mastery.REPEATER.getCost();
        double siegeImps = 8.0 / fee, repeaterImps = 4.0 / fee;
        assert siegeImps > repeaterImps;
        double siegeFinal = (8 * .5 + 2 * .5) / fee;
        double repeaterFinal = (4 * .5 + 10 * .5) / fee;
        near(siegeFinal, 5.0 / fee);
        near(repeaterFinal, 7.0 / fee);
        assert repeaterFinal > siegeFinal;
        System.out.println("C89 PASS");
    }
}
