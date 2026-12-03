/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks paused input, held-tick replay, mouse inventory and lane cursor placement.
 */
package towerdefense.ui;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.run.CommandRecord;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Relic;
import towerdefense.climb.run.RunCommands;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

final class BattleInteractionChecks {
    private BattleInteractionChecks() { }

    static void run() throws Exception {
        pauseBatch();
        inventory();
        quartermaster();
        pausedInspection();
        emptyPreview();
    }

    private static void pauseBatch() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
        int slot = 0;
        while (!run.getDoors().get(slot).getMapName().equals("Mill Stream")) slot++;
        World world = run.enterDoor(slot);
        try (BattleUiFixture ui = new BattleUiFixture(run)) {
            int wallet = world.getPlayer().getGold();
            int wave = world.getCurrentWave();
            double countdown = world.getSecondsToNextWave();
            assert countdown == Double.POSITIVE_INFINITY;
            long tick = run.getCommands().getTick();
            int initial = run.getCommands().getHistory().size();
            assert wallet >= world.getBuildCost(TowerType.BALLISTA) && world.canPlace(0, 2);
            ui.keys(KeyEvent.VK_ESCAPE, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER, KeyEvent.VK_1,
                    KeyEvent.VK_SPACE, KeyEvent.VK_ESCAPE);
            ui.drain();
            assert world.getState() == GameState.BUILD;
            assert world.getPlayer().getGold() == wallet && world.getTowerAt(0, 2) == null;
            assert world.getCurrentWave() == wave && world.getSecondsToNextWave() == countdown;
            assert run.getCommands().getTick() == tick;
            List<CommandRecord> records = run.getCommands().getHistory();
            assert records.size() == initial + 2;
            CommandRecord pause = records.get(initial), resume = records.get(initial + 1);
            assert pause.getAction() == CommandAction.PAUSE && resume.getAction() == CommandAction.PAUSE;
            assert pause.getPhase().equals("COUNTDOWN") && resume.getPhase().equals("PAUSED");
            assert pause.getTick() == tick && resume.getTick() == tick && resume.getSequence() == pause.getSequence() + 1;
            World replay = RunCommands.replay(new File("."), run.getSeed(), records, tick).getWorld();
            assert replay.getState() == GameState.BUILD && replay.getPlayer().getGold() == wallet;
            assert replay.getTowerAt(0, 2) == null && replay.getSecondsToNextWave() == countdown;
        }
    }

    private static void inventory() throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("old_crossroads", List.of(Relic.values()))) {
            assert ui.map().cursorTile().equals(new Point(0, 3));
            Tower tower = ui.world().placeTower(TowerType.BALLISTA, 2, 2);
            ui.tile(2, 2);
            ui.side().refresh();
            ClimbTowerCard card = ui.towerCard();
            assert card.isVisible() && ui.map().getSelectedTower() == tower;
            ui.click(ui.button("Run inventory"));
            RunInventoryCard inventory = ui.inventory();
            assert inventory.isVisible() && !card.isVisible();
            int x = inventory.getWidth() - 24, y = inventory.getHeight() - 10;
            ui.mouse(inventory, MouseEvent.MOUSE_MOVED, x, y);
            assert ui.message().contains(Relic.GIANTS_RIME.getDescription()) : ui.message();
            ui.click(ui.button("Close inventory"));
            assert card.isVisible() && !inventory.isVisible();
            assert ui.map().getSelectedTower() == tower && ui.map().cursorTile().equals(new Point(2, 2));
        }
    }

    private static void quartermaster() throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of(Relic.QUARTERMASTER))) {
            int wallet = ui.world().getPlayer().getGold();
            ui.click(ui.button("Run inventory"));
            assert !ui.message().contains("Spent");
            ui.click(ui.button("Close inventory"));
            ui.keys(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER, KeyEvent.VK_1);
            ui.click(ui.button("Run inventory"));
            ui.drain();
            ui.side().refresh();
            assert ui.message().contains("Spent this floor") && ui.world().getPlayer().getGold() == wallet;
            ui.click(ui.button("Close inventory"));
            ui.keys(KeyEvent.VK_ENTER, KeyEvent.VK_S);
            ui.drain();
            assert ui.world().getTowerAt(0, 2) == null && ui.world().getPlayer().getGold() == wallet;
            ui.click(ui.button("Run inventory"));
            assert ui.message().contains("Spent this floor");
            ui.click(ui.button("Close inventory"));
            ui.keys(KeyEvent.VK_ENTER, KeyEvent.VK_1);
            ui.drain();
            assert ui.world().getPlayer().getGold() == wallet - 60;
        }
    }

    private static void pausedInspection() throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of(Relic.EARLY_BIRD))) {
            Tower tower = ui.world().placeTower(TowerType.BALLISTA, 0, 2);
            ui.keys(KeyEvent.VK_SPACE);
            ui.drain();
            ui.world().update(towerdefense.core.GameConfig.STEP);
            ui.keys(KeyEvent.VK_ESCAPE);
            ui.drain();
            ui.side().refresh();
            int history = ui.run().getCommands().getHistory().size();
            int gold = ui.world().getPlayer().getGold();
            assert ui.world().getState() == GameState.PAUSED;
            ui.tile(0, 2);
            assert ui.map().getSelectedTower() == tower;
            ui.keys(KeyEvent.VK_U, KeyEvent.VK_Q, KeyEvent.VK_E, KeyEvent.VK_M, KeyEvent.VK_S,
                    KeyEvent.VK_T, KeyEvent.VK_F, KeyEvent.VK_SPACE);
            ui.click(ui.button("Speed"));
            ui.click(ui.button("Call"));
            ui.tile(1, 2);
            ui.keys(KeyEvent.VK_ENTER, KeyEvent.VK_1);
            ui.click(ui.button("Run inventory"));
            assert ui.message().contains(Relic.EARLY_BIRD.getDescription());
            ui.click(ui.button("Close inventory"));
            WavePreview preview = ui.preview();
            ui.mouse(preview, MouseEvent.MOUSE_MOVED, 16, 24);
            assert ui.message().startsWith("Goblin");
            ui.drain();
            assert ui.run().getCommands().getHistory().size() == history && ui.world().getPlayer().getGold() == gold;
            assert ui.world().getTowerAt(0, 2) == tower && ui.world().getTowerAt(1, 2) == null;
            ui.click(ui.musicButton());
            ui.click(ui.button("Resume"));
            ui.drain();
            List<CommandRecord> records = ui.run().getCommands().getHistory();
            assert records.size() == history + 2;
            assert records.get(history).getAction() == CommandAction.MUSIC;
            assert records.getLast().getAction() == CommandAction.PAUSE && ui.world().getState() == GameState.BUILD;
        }
    }

    private static void emptyPreview() throws Exception {
        try (BattleUiFixture ui = new BattleUiFixture("mill_stream", List.of())) {
            String hint = ui.message();
            ClimbUiChecks.key(ui.battle(), "TAB");
            ClimbUiChecks.key(ui.battle(), "shift TAB");
            assert ui.message().equals(hint);
            ui.keys(KeyEvent.VK_SPACE);
            ui.drain();
            ui.world().update(towerdefense.core.GameConfig.STEP);
            ClimbUiChecks.key(ui.battle(), "shift TAB");
            assert ui.message().startsWith("Goblin");
            ui.keys(KeyEvent.VK_SPACE);
            ui.drain();
            ui.side().refresh();
            assert !ui.message().startsWith("Goblin");
        }
    }
}
