/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks the call, sale, fusion and door values presented by the climb interface.
 */
package towerdefense.ui;

import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Door;
import towerdefense.climb.run.Omen;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.ModifierSet;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

final class BattleQuoteChecks {
    private BattleQuoteChecks() { }

    static void run() throws Exception {
        for (boolean bird : List.of(false, true)) {
            for (boolean buyFirst : List.of(false, true)) {
                for (int late = 0; late <= 1; late++) callBoundaries(bird, buyFirst, late);
            }
        }
        combatRefund();
        confirmations();
        door();
    }

    private static void callBoundaries(boolean bird, boolean buyFirst, int late) throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("mill_stream", bird ? List.of(Relic.EARLY_BIRD) : List.of())) {
            for (int wave = 1; wave <= 2; wave++) {
                ui.world().update((wave == 1 ? 10 : 5) + late * GameConfig.STEP);
                int before = ui.world().getPlayer().getGold();
                int bonus = wave == 1 || late == 1 ? 0 : 15 * (bird ? 2 : 1);
                if (buyFirst) buyBallista(ui, wave - 1);
                ui.side().refresh();
                assert ui.button("Call").getText().contains("+" + bonus + " gold");
                ui.click(ui.button("Call"));
                ui.drain();
                if (!buyFirst) buyBallista(ui, wave - 1);
                assert ui.world().getPlayer().getGold() == before + bonus - 60;
                assert ui.world().getCurrentWave() == wave;
                if (wave == 1) ui.world().update(GameConfig.STEP);
            }
        }
    }

    private static void buyBallista(BattleUiFixture ui, int col) {
        ui.tile(col, 2);
        ui.keys(KeyEvent.VK_1);
        ui.drain();
        assert ui.world().getTowerAt(col, 2).getType() == TowerType.BALLISTA;
    }

    private static Tower mastered(World world, TowerType type, int col, Mastery choice) throws Exception {
        Tower tower = world.placeTower(type, col, 2);
        world.upgradeTower(tower);
        world.upgradeTower(tower);
        world.masterTower(tower, choice);
        return tower;
    }

    private static void combatRefund() throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of(Relic.SCRAP_DEALER))) {
            World world = ui.world();
            world.getPlayer().earn(1000);
            int initial = world.getPlayer().getGold();
            Tower beacon = mastered(world, TowerType.CHILL_BEACON, 0, Mastery.BRITTLE);
            int paid = Boolean.getBoolean("climb.baseline") ? 310 : 235;
            int refund = paid * 70 / 100;
            assert initial - world.getPlayer().getGold() == paid;
            ClimbTowerMenu menu = new ClimbTowerMenu(world);
            menu.select(beacon);
            assert menu.description(ClimbTowerMenu.Action.SELL).contains(paid + " gold");
            ui.keys(KeyEvent.VK_SPACE);
            ui.drain();
            int before = world.getPlayer().getGold();
            assert menu.description(ClimbTowerMenu.Action.SELL).contains(refund + " gold");
            ui.tile(0, 2);
            ui.keys(KeyEvent.VK_S);
            ui.drain();
            assert world.getPlayer().getGold() == before + refund;
            mastered(world, TowerType.CHILL_BEACON, 1, Mastery.BRITTLE);
            assert before - world.getPlayer().getGold() == paid - refund;
        }
    }

    private static void confirmations() throws Exception {
        for (boolean standard : List.of(false, true)) {
            try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of())) {
                World world = ui.world();
                world.getPlayer().earn(2000);
                Tower carrier = mastered(world, TowerType.BALLISTA, 0, Mastery.SIEGE_BOLT);
                mastered(world, standard ? TowerType.WAR_BANNER : TowerType.TESLA_COIL, 1,
                        standard ? Mastery.TITHE : Mastery.STORM_COIL);
                FusionPicker picker = new FusionPicker(world, new BattleOrders(world, ui.run(), ui.side()::showMessage),
                        ui.side()::showMessage);
                picker.open(carrier);
                assert picker.confirmationText().isEmpty();
                picker.key(KeyEvent.VK_ENTER);
                String text = picker.confirmationText();
                assert text.contains("at (0, 2)") && text.contains("60 gold");
                assert text.contains(standard ? "Ballista Standard" : "Railgun");
                assert text.contains(standard ? "Standard +30% speed" : "150 damage");
                assert text.contains(standard ? "Ballista level 3, Siege Bolt (carried)" : "Ballista level 3, Siege Bolt (consumed)");
                assert text.contains(standard ? "War Banner level 3, Tithe (consumed)" : "Tesla Coil level 3, Storm Coil (consumed)");
                picker.key(KeyEvent.VK_ESCAPE);
                assert world.getTowers().size() == 2;
            }
        }
    }

    private static void door() {
        for (boolean rime : List.of(false, true)) {
            Modifier rules = rime ? new ModifierSet(List.of(Difficulty.WARLORD.modifier(), Relic.GIANTS_RIME.newModifier()))
                    : Difficulty.KNIGHT.modifier();
            Random random = new Random(0);
            Door thick;
            do {
                thick = Door.deal(5, rules, random).stream().filter(d -> d.getOmen() == Omen.THICK_HIDES)
                        .findFirst().orElse(null);
            } while (thick == null);
            BigDecimal thickPercent = BigDecimal.valueOf(135);
            if (rime) {
                thickPercent = thickPercent.multiply(BigDecimal.valueOf(Difficulty.WARLORD.getHpFactor()))
                        .multiply(BigDecimal.valueOf(1.10));
            }
            String percent = thickPercent.stripTrailingZeros().toPlainString() + "%";
            assert thick.getBattleStats().contains("HP " + percent + " · Shield " + percent);
            int wallet = Boolean.getBoolean("climb.baseline") ? 360 : 665;
            assert thick.getBattleStats().contains(wallet + " gold") && thick.getBattleStats().contains("Speed 100%");
        }
    }
}
