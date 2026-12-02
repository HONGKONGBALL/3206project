/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises climb purchases, receipts, fusion recipes and wave income.
 */
package towerdefense.test;

import static towerdefense.entity.tower.TowerType.*;
import java.io.File;
import java.util.List;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.InsufficientGoldException;
import towerdefense.exception.InvalidActionException;
import towerdefense.exception.InvalidPlacementException;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Transaction and countdown regressions using the ordinary battle controls. */
final class CommerceChecks {
    private static final List<TowerType> BASES = List.of(BALLISTA, TESLA_COIL, CHILL_BEACON,
            BOMBARD, VENOM_SPIRE, WAR_BANNER);
    private final GameMap map;

    private CommerceChecks() throws Exception {
        map = MapLoader.load(new File("data/maps/climb/old_crossroads.txt"));
    }

    static void run() throws Exception {
        CommerceChecks suite = new CommerceChecks();
        suite.roster();
        suite.masteries();
        suite.recipes();
        suite.standards();
        suite.invalidFusion();
        suite.refunds();
        suite.discounts();
        suite.waveClock();
        callThresholds(new java.io.PrintWriter(java.io.Writer.nullWriter()));
        System.out.println("C48 PASS");
        suite.clearIncome();
    }

    private World floor(Modifier rules) {
        World world = World.climb(map, List.of(), rules, 1, 20, false, BASES);
        world.getPlayer().earn(4000);
        return world;
    }

    private ClimbTower max(World world, TowerType type, int col, int row) throws Exception {
        Tower tower = world.placeTower(type, col, row);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        return (ClimbTower) tower;
    }

    private void roster() throws Exception {
        List<TowerType> offered = List.of(CHILL_BEACON, BALLISTA);
        World floor = World.climb(map, List.of(), Modifier.NONE, 4, 16, true, offered);
        int leanGold = (towerdefense.climb.ClimbConfig.BASE_GOLD + 3 * towerdefense.climb.ClimbConfig.FLOOR_GOLD) * 7 / 10;
        assert floor.getPlayer().getGold() == leanGold && floor.getBuildTypes().equals(offered);
        for (TowerType locked : List.of(TESLA_COIL, RAILGUN, ARROW)) {
            try {
                floor.placeTower(locked, 4, 0);
                throw new AssertionError("Locked blueprint " + locked);
            } catch (InvalidPlacementException expected) {
                assert floor.getPlayer().getGold() == leanGold && floor.getTowers().isEmpty();
            }
        }
        assert new World(map, List.of()).getBuildTypes().equals(List.of(ARROW, CANNON, ICE));
        System.out.println("C40 PASS");
    }

    private void masteries() throws Exception {
        for (Mastery choice : Mastery.values()) {
            World world = floor(Modifier.NONE);
            ClimbTower tower = (ClimbTower) world.placeTower(choice.getType(), 4, 0);
            assert !world.getTowerActions().masteryLockReason(tower, choice).isEmpty();
            world.upgradeTower(tower);
            world.upgradeTower(tower);
            assert world.getTowerActions().masteryChoices(tower).contains(choice);
            assert world.getTowerActions().masteryLockReason(tower, choice).isEmpty();
            int before = world.getPlayer().getGold();
            world.masterTower(tower, choice);
            assert tower.getMastery() == choice && before - world.getPlayer().getGold() == choice.getCost();
            try {
                world.masterTower(tower, choice);
                throw new AssertionError("Repeat mastery");
            } catch (InvalidActionException expected) {
                assert before - world.getPlayer().getGold() == choice.getCost();
            }
        }
        System.out.println("C41 PASS");
    }

    private void recipes() throws Exception {
        TowerType[][] recipes = {{BALLISTA, TESLA_COIL, RAILGUN}, {BALLISTA, BOMBARD, SIEGE_ENGINE},
                {TESLA_COIL, VENOM_SPIRE, ARC_BLIGHT}, {CHILL_BEACON, BOMBARD, CRYO_MORTAR},
                {CHILL_BEACON, VENOM_SPIRE, FROSTBITE_SPIRE}};
        for (TowerType[] recipe : recipes) {
            for (int order = 0; order < 2; order++) {
                World world = floor(Modifier.NONE);
                ClimbTower a = max(world, recipe[order], 4, 0);
                ClimbTower b = max(world, recipe[1 - order], 5, 0);
                int paid = world.getTowerActions().getPaid(a) + world.getTowerActions().getPaid(b) + 60;
                String quote = world.getTowerActions().previewFusion(a, b);
                assert quote.contains(recipe[2].getDisplayName()) && quote.contains("(4, 0)");
                assert quote.contains("60 gold") && quote.contains(a.getDisplayName()) && quote.contains(b.getDisplayName());
                int gold = world.getPlayer().getGold();
                Tower result = world.fuseTowers(a, b);
                assert result.getType() == recipe[2] && world.getTowerAt(4, 0) == result;
                assert world.getTowerAt(5, 0) == null && world.getTowers().size() == 1;
                assert world.getPlayer().getGold() == gold - 60 && world.getTowerActions().getPaid(result) == paid;
                assert world.getTowerActions().fusionPartners(result).isEmpty();
                assert world.getTowerActions().masteryChoices(result).isEmpty() && result.isMaxLevel();
                assert world.sellTower(result) == paid;
            }
        }
        System.out.println("C42 PASS");
    }

    private void standards() throws Exception {
        for (Mastery choice : Mastery.values()) {
            if (choice.getType() == WAR_BANNER) { continue; }
            for (int order = 0; order < 2; order++) {
                World world = floor(Modifier.NONE);
                ClimbTower carrier = max(world, choice.getType(), 4, 0);
                ClimbTower banner = max(world, WAR_BANNER, 5, 0);
                world.masterTower(carrier, choice);
                world.masterTower(banner, Mastery.TITHE);
                Tower selected = order == 0 ? carrier : banner;
                Tower partner = order == 0 ? banner : carrier;
                String preview = world.getTowerActions().previewFusion(selected, partner);
                assert preview.contains(choice + " (carried)") && preview.contains("Tithe (consumed)");
                int total = world.getTowerActions().getPaid(selected) + world.getTowerActions().getPaid(partner) + 60;
                ClimbTower product = (ClimbTower) world.fuseTowers(selected, partner);
                assert product.isHybrid() && product.isStandard() && product.getLevel() == 3;
                assert product.getMastery() == choice && product.getType() == carrier.getType();
                assert product.getCol() == selected.getCol() && world.getTowerActions().getPaid(product) == total;
            }
        }
        System.out.println("C43 PASS");
    }

    private void invalidFusion() throws Exception {
        World world = floor(Modifier.NONE);
        Tower selected = max(world, BALLISTA, 4, 0);
        Tower diagonal = max(world, TESLA_COIL, 5, 1);
        Tower same = max(world, BALLISTA, 4, 1);
        Tower partner = max(world, TESLA_COIL, 5, 0);
        assert world.getTowerActions().fusionPartners(selected).equals(List.of(partner));
        for (Tower invalid : List.of(diagonal, same, selected)) {
            try {
                world.fuseTowers(selected, invalid);
                throw new AssertionError("Invalid pair");
            } catch (InvalidActionException expected) {
                assert world.getTowers().size() == 4 && selected.isAlive() && invalid.isAlive();
            }
        }
        world.getPlayer().spend(world.getPlayer().getGold() - 59);
        assert !world.getTowerActions().fusionLockReason(selected, partner).isEmpty();
        try {
            world.fuseTowers(selected, partner);
            throw new AssertionError("Unaffordable fusion");
        } catch (InsufficientGoldException expected) {
            assert expected.getRequired() == 60 && world.getPlayer().getGold() == 59;
            assert world.getTowers().size() == 4;
        }
        System.out.println("C44 PASS");
    }

    private void refunds() throws Exception {
        World world = floor(Modifier.NONE);
        Tower undo = max(world, BALLISTA, 4, 0);
        assert world.sellTower(undo) == 175;
        Tower old = max(world, BALLISTA, 4, 0);
        world.startNextWave();
        Tower fresh = max(world, TESLA_COIL, 5, 0);
        assert world.getTowerActions().getRefund(old) == 122;
        Tower rail = world.fuseTowers(old, fresh);
        assert world.getTowerActions().getPaid(rail) == 465;
        assert world.sellTower(rail) == 325;
        System.out.println("C45 PASS");
    }

    private void discounts() throws Exception {
        Modifier rules = new Modifier() {
            @Override public int firstBuildCost(int cost) { return 0; }
            @Override public int masteryCost(int cost) { return cost / 2; }
            @Override public int fusionCost(int cost) { return 0; }
            @Override public int sellPercent(int percent) { return 100; }
        };
        World world = floor(rules);
        assert world.getBuildCost(BALLISTA) == 0 && world.getBuildCost(TESLA_COIL) == 0;
        Tower a = max(world, BALLISTA, 4, 0);
        world.masterTower(a, Mastery.REPEATER);
        assert world.getTowerActions().getPaid(a) == 45 + 70 + Mastery.REPEATER.getCost() / 2;
        world.startNextWave();
        Tower b = max(world, TESLA_COIL, 5, 0);
        assert world.getTowerActions().getPaid(b) == 80 + 60 + 90;
        Tower result = world.fuseTowers(a, b);
        assert world.sellTower(result) == (345 + Mastery.REPEATER.getCost() / 2) * 70 / 100;
        System.out.println("C46 PASS");
    }

    private void waveClock() throws Exception {
        World world = floor(Modifier.NONE);
        ClimbTower prepared = max(world, TESLA_COIL, 4, 0);
        assert prepared.getCooldownTicks() == 0;
        world.startNextWave();
        ClimbTower changed = (ClimbTower) world.placeTower(BALLISTA, 5, 0);
        assert changed.getCooldownTicks() == 66;
        world.upgradeTower(changed);
        world.upgradeTower(changed);
        world.masterTower(changed, Mastery.REPEATER);
        assert changed.getCooldownTicks() == 27;
        ClimbTower product = (ClimbTower) world.fuseTowers(prepared, changed);
        assert product.getCooldownTicks() == 132;
        world.sellTower(product);
        ClimbTower rebuilt = (ClimbTower) world.placeTower(TESLA_COIL, 4, 0);
        assert rebuilt.getCooldownTicks() == (int)Math.ceil(60 * TESLA_COIL.stats().interval());
        System.out.println("C47 PASS");
    }

    private World twoWaves(Modifier modifier) {
        List<SpawnGroup> groups = List.of(new SpawnGroup(2, Form.GOBLIN, 1, 0, 0, 1, false));
        return World.climb(map, groups, modifier, 1, 20, false, BASES);
    }

    static void callThresholds(java.io.PrintWriter out) throws Exception {
        CommerceChecks suite = new CommerceChecks();
        out.println("wave\tearlyBird\tpurchaseFirst\tticksPastHalf\tbonus\twallet" + SummitEvidence.ID_HEADER);
        Modifier bird = new Modifier() {
            @Override public int earlyCallBonus(int bonus) { return 2 * bonus; }
        };
        for (Modifier modifier : List.of(Modifier.NONE, bird)) {
            for (boolean purchaseFirst : List.of(false, true)) for (int late = 0; late <= 1; late++) {
                World world = suite.twoWaves(modifier);
                world.update(10 + late * GameConfig.STEP);
                if (purchaseFirst) world.placeTower(BALLISTA,4,0);
                world.startNextWave();
                world.startNextWave();
                if (!purchaseFirst) world.placeTower(BALLISTA,4,0);
                int first = late == 0 ? modifier.earlyCallBonus(30) : 0;
                assert world.getPlayer().getGold() == towerdefense.climb.ClimbConfig.BASE_GOLD - 60 + first;
                out.printf("1\t%b\t%b\t%d\t%d\t%d%s%n",modifier==bird,purchaseFirst,late,
                        world.getPlayer().getGold() + 60 - towerdefense.climb.ClimbConfig.BASE_GOLD,world.getPlayer().getGold(),SummitEvidence.ID);
                world.update(GameConfig.STEP);
                world.update(5 + late * GameConfig.STEP);
                int before = world.getPlayer().getGold();
                if (purchaseFirst) world.placeTower(BALLISTA,5,0);
                world.startNextWave();
                world.startNextWave();
                assert world.getPlayer().getGold() == before - (purchaseFirst ? 60 : 0) + (late == 0 ? modifier.earlyCallBonus(15) : 0);
                if (!purchaseFirst) world.placeTower(BALLISTA,5,0);
                assert world.getPlayer().getGold() == before - 60 + (late == 0 ? modifier.earlyCallBonus(15) : 0);
                out.printf("2\t%b\t%b\t%d\t%d\t%d%s%n",modifier==bird,purchaseFirst,late,
                        world.getPlayer().getGold()+60-before,world.getPlayer().getGold(),SummitEvidence.ID);
            }
        }
    }

    private void clearIncome() throws Exception {
        World world = twoWaves(Modifier.NONE);
        Tower old = world.placeTower(BALLISTA, 4, 0);
        world.update(20);
        assert world.getState() == GameState.BUILD && world.getCurrentWave() == 1;
        assert world.getLastWaveBonus() == 30 && world.getPlayer().getGold() == towerdefense.climb.ClimbConfig.BASE_GOLD - 60 + 30;
        Tower current = world.placeTower(TESLA_COIL, 5, 0);
        assert world.sellTower(current) == 80;
        world.upgradeTower(old);
        assert world.sellTower(old) == 73;
        world.update(10);
        assert world.getState() == GameState.WAVE;
        world.damageEnemy(world.getEnemies().get(0), 10000);
        world.update(GameConfig.STEP);
        assert world.getState() == GameState.VICTORY && world.getLastWaveBonus() == 35;
        System.out.println("C49 PASS");
    }
}
