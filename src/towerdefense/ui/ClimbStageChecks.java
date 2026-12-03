/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Drives the title, difficulty and inter-floor cards on an off-screen Swing host.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunStage;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;

/** Drives the same controller and card bindings used by the window. */
final class ClimbStageChecks implements ClimbScreens {
    private ChoicePanel choices;
    private ClimbRun run;
    private World world;
    private Consumer<Boolean> ended;
    private boolean result;

    static void run() {
        ClimbStageChecks host = new ClimbStageChecks();
        ClimbController controller = new ClimbController(host, new File("."));
        TitlePanel title = new TitlePanel(controller::showDifficulty);
        host.checkDevelopers(title);
        ClimbUiChecks.key(title, "released ENTER");
        assert host.choices != null;
        ClimbUiChecks.key(title, "C");
        host.key("2");
        for (int floor = 1; floor <= 4; floor++) {
            host.key("1");
            assert host.run.getStage() == RunStage.BATTLE && host.run.getFloor() == floor;
            assert host.run.getDifficulty() == Difficulty.KNIGHT;
            host.finish(floor < 4);
            if (floor == 4) break;
            assert host.run.getStage() == RunStage.SPOILS;
            host.key(floor == 1 ? "S" : "1");
            if (floor == 3) {
                assert host.run.getStage() == RunStage.BLUEPRINT;
                host.key("1");
            }
            assert host.run.getStage() == RunStage.CAMP;
            if (floor == 1) host.mendAndReroll();
            host.key("ENTER");
            assert host.run.getStage() == RunStage.DOORS;
        }
        assert host.result && !host.run.isVictory();
    }

    /** Exercises the card through the title buttons, pointer targets and keyboard bindings. */
    private void checkDevelopers(TitlePanel title) {
        title.setSize(title.getPreferredSize());
        JourneyInputs.clickButton(title, "Developers");
        int centerX = title.getWidth() / 2;
        int centerY = title.getHeight() / 2;
        Component overlay = title.getComponentAt(centerX, centerY);
        assert overlay instanceof CreditsOverlay && overlay.isVisible();
        ClimbUiChecks.key(title, "released ENTER");
        ClimbUiChecks.key(title, "C");
        assert choices == null;
        JourneyInputs.click(overlay, centerX, centerY, MouseEvent.BUTTON1);
        assert overlay.isVisible();
        assert title.getComponentAt(5, 5) == overlay;
        JourneyInputs.click(overlay, 5, 5, MouseEvent.BUTTON1);
        assert !overlay.isVisible();
        JourneyInputs.clickButton(title, "Developers");
        ClimbUiChecks.key(title, "ESCAPE");
        assert !overlay.isVisible();
    }

    private void key(String stroke) { ClimbUiChecks.key(choices, stroke); }

    private void mendAndReroll() {
        int lives = run.getLives();
        int wallet = run.getShards();
        int price = run.getCamp().getMendPrice();
        key("4");
        assert run.getLives() == lives + towerdefense.climb.run.RunConfig.MEND_LIVES;
        assert run.getShards() == wallet - price;
        boolean enabled = run.getCamp().canReroll();
        wallet = run.getShards();
        key("R");
        assert run.getShards() == wallet - (enabled ? towerdefense.climb.run.RunConfig.REROLL_PRICE : 0);
    }

    private void finish(boolean killEnemies) {
        synchronized (world) {
            while (world.getState() == GameState.BUILD || world.getState() == GameState.WAVE) {
                if (world.getState() == GameState.BUILD) world.startNextWave();
                world.update(GameConfig.STEP);
                if (killEnemies) {
                    for (Enemy enemy : List.copyOf(world.getEnemies())) {
                        if (enemy.isTargetable()) world.damageEnemy(enemy, enemy.getMaxHp() + 1);
                    }
                }
            }
        }
        ended.accept(world.getState() == GameState.VICTORY);
    }

    /** Paints the current choice screen at game resolution. */
    @Override
    public void showChoice(ChoicePanel panel) {
        choices = panel;
        ClimbUiChecks.paint(panel, 1000, 480);
    }

    /** Captures the battle created for this door. */
    @Override
    public void showClimbBattle(World battle, ClimbRun active, Consumer<Boolean> done) {
        world = battle;
        run = active;
        ended = done;
    }

    /** Records the reached result screen. */
    @Override
    public void showResult(ClimbRun active) { result = true; }

    /** Reports a missing fixture map as a failed test. */
    @Override
    public void showMapError(String message) { throw new AssertionError(message); }
}
