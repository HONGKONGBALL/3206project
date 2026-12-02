/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Captures real choice and result panels along a fixed-seed climb.
 */
package towerdefense.ui;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JTextField;
import towerdefense.climb.run.Camp;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunStage;
import towerdefense.climb.run.Relic;
import towerdefense.test.ClimbShotWorld;
import towerdefense.core.World;

/** Advances a seeded run through each of its production screens. */
final class ClimbShotStages implements ClimbScreens {
    private static final String[] MAPS = {"Mill Stream", "Old Crossroads", "", "Frozen Lake", "Twin Passes", "",
            "Lava Switchback", "Caldera Fork", "", "Spire Gate"};
    private final ClimbShotGallery gallery;
    private final File root = new File(".");
    private final ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0, root);
    private final ClimbController controller = new ClimbController(this, root, run);
    private ChoicePanel choice;
    private boolean campCaptured;

    ClimbShotStages(ClimbShotGallery gallery) { this.gallery = gallery; }

    void capture() throws Exception {
        gallery.save("title", new TitlePanel(() -> {}, controller::showDifficulty));
        controller.showDifficulty();
        gallery.save("difficulty", choice);
        for (int floor = 1; floor <= MAPS.length; floor++) {
            if (floor % 3 == 1) stage("doors-" + run.getAct().name().toLowerCase(java.util.Locale.ROOT));
            String map = MAPS[floor - 1];
            int slot = 0;
            while (!map.isEmpty() && !map.equals(run.getDoors().get(slot).getMapName())) slot++;
            World battle = run.enterDoor(slot);
            synchronized (battle) {
                if (!map.isEmpty()) new ClimbShotBattle(gallery, run, battle).capture(map);
                ClimbShotWorld.finish(battle, true);
            }
            if (run.isVictory()) break;
            if (floor == 1) stage("spoils");
            run.takeSpoils(0);
            if (run.getStage() == RunStage.BLUEPRINT) {
                if (floor == 3) stage("blueprint");
                run.takeBlueprint(0);
            }
            captureCamp();
            run.leaveCamp();
        }
        if (!run.isVictory() || !campCaptured) throw new IllegalStateException("Missing terminal or camp fixture.");
        ClimbRun loss = new ClimbRun(Difficulty.WARLORD, 16, root);
        for (int floor = 1; floor < 3; floor++) {
            World prior = loss.enterDoor(0);
            synchronized (prior) { ClimbShotWorld.finish(prior, true); }
            if (floor == 1) {
                int slot = loss.getSpoils().indexOf(Relic.CARTOGRAPHER);
                if (slot < 0) throw new IllegalStateException("Seed 16 must offer Cartographer on floor one");
                loss.takeSpoils(slot);
            } else {
                loss.takeSpoils(0);
            }
            loss.leaveCamp();
            if (floor == 1) {
                if (loss.getDoors().size() != 4) throw new IllegalStateException("Cartographer must offer four doors");
                new ClimbController(this, root, loss).showStage();
                gallery.save("doors-cartographer", choice);
            }
        }
        World last = loss.enterDoor(0);
        synchronized (last) { ClimbShotWorld.finish(last, false); }
        results(loss);
    }

    private void captureCamp() throws IOException {
        if (campCaptured || run.getFloor() < 2) return;
        Camp camp = run.getCamp();
        for (int slot = 0; slot < 3; slot++) {
            if (!camp.canBuy(slot)) continue;
            stage("camp-affordable");
            run.buy(slot);
            stage("camp-sold");
            while (camp.canMend()) run.mend();
            while (camp.canReroll()) run.reroll();
            stage("camp-unaffordable");
            campCaptured = true;
            return;
        }
    }

    private void stage(String name) throws IOException {
        controller.showStage();
        gallery.save(name, choice);
    }

    private void results(ClimbRun loss) throws IOException {
        Path scratch = Files.createTempDirectory("climb-shot-scores-");
        Path data = scratch.resolve("data");
        Path file = data.resolve("climb-scores.txt");
        try {
            Files.createDirectory(data);
            Files.write(file, List.of("27860,10,KNIGHT,Rowan", "23842,9,WARLORD,Ash",
                    "19120,8,KNIGHT,Mira", "14675,7,SQUIRE,Reed", "9020,5,KNIGHT,Iris"));
            result("result-loss", loss, scratch);
            Files.write(file, List.of("7100,4,SQUIRE,Elm", "6110,4,KNIGHT,Sol", "3080,2,WARLORD,Wren",
                    "2710,2,KNIGHT,Rue", "1600,1,SQUIRE,Fen"), java.nio.file.StandardOpenOption.APPEND);
            result("result-win", run, scratch);
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(data);
            Files.deleteIfExists(scratch);
        }
    }

    private void result(String name, ClimbRun result, Path scratch) throws IOException {
        RunResultPanel panel = new RunResultPanel(result, scratch.toFile(), () -> {});
        for (Component component : panel.getComponents()) {
            if (component instanceof JTextField) ((JTextField) component).setText("Aster");
        }
        gallery.save(name, panel);
    }

    /** Receives the current production choice panel. */
    @Override
    public void showChoice(ChoicePanel panel) { choice = panel; }
    /** Guards against an unexpected battle transition from a captured choice. */
    @Override
    public void showClimbBattle(World world, ClimbRun active, Consumer<Boolean> ended) {
        throw new IllegalStateException("Unexpected battle transition");
    }
    /** Guards against an unexpected result transition from a captured choice. */
    @Override
    public void showResult(ClimbRun active, File directory) { throw new IllegalStateException("Unexpected result"); }
    /** Surfaces map errors to the gallery caller. */
    @Override
    public void showMapError(String message) { throw new IllegalStateException(message); }
}
