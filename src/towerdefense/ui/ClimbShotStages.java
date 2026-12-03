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
    private final ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
    private final ClimbController controller = new ClimbController(this, root, run);
    private ChoicePanel choice;
    private boolean campCaptured;

    ClimbShotStages(ClimbShotGallery gallery) { this.gallery = gallery; }

    void capture() throws Exception {
        TitlePanel title = new TitlePanel(controller::showDifficulty);
        gallery.save("title", title);
        JourneyInputs.clickButton(title, "Developers");
        gallery.save("title-developers", title);
        controller.showDifficulty();
        gallery.save("difficulty", choice);
        ClimbRun loss = null;
        for (int floor = 1; floor <= MAPS.length; floor++) {
            if (floor % 3 == 1) stage("doors-" + run.getAct().name().toLowerCase(java.util.Locale.ROOT));
            String map = MAPS[floor - 1];
            int slot = 0;
            while (!map.isEmpty() && !map.equals(run.getDoors().get(slot).getMapName())) slot++;
            World battle = run.enterDoor(slot);
            if (floor == 1) loss = cartographerRun(battle);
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
        results(loss);
    }

    private ClimbRun cartographerRun(World opening) throws Exception {
        ClimbRun loss;
        synchronized (opening) {
            loss = ClimbRun.standalone(Difficulty.WARLORD, 0, 1, opening.getMap(),
                    ClimbShotWorld.schedule(opening), List.of(), List.of(Relic.CARTOGRAPHER));
        }
        World floor = loss.getWorld();
        for (int number = 1; number < 3; number++) {
            synchronized (floor) { ClimbShotWorld.finish(floor, true); }
            loss.takeSpoils(0);
            loss.leaveCamp();
            if (number == 1) {
                if (loss.getDoors().size() != 4) throw new IllegalStateException("Cartographer must offer four doors");
                new ClimbController(this, root, loss).showStage();
                gallery.save("doors-cartographer", choice);
            }
            floor = loss.enterDoor(0);
        }
        synchronized (floor) { ClimbShotWorld.finish(floor, false); }
        if (loss.getStage() != RunStage.RESULT || loss.isVictory()) {
            throw new IllegalStateException("Expected a settled defeat");
        }
        return loss;
    }

    private void captureCamp() throws IOException {
        if (campCaptured) return;
        Camp camp = run.getCamp();
        for (int slot = 0; slot < 3; slot++) {
            if (!camp.canBuy(slot)) return;
        }
        for (int slot = 0; slot < 3; slot++) {
            int remaining = run.getShards() - camp.getOffer(slot).orElseThrow().getPrice();
            if (remaining < camp.getMendPrice()) continue;
            stage("camp-affordable");
            run.buy(slot);
            if (!camp.isSold(slot)) throw new IllegalStateException("Expected a sold camp offer");
            stage("camp-sold");
            while (camp.canMend()) run.mend();
            while (camp.canReroll()) run.reroll();
            if (camp.canBuy(0) || camp.canBuy(1) || camp.canBuy(2) || camp.canMend()) {
                throw new IllegalStateException("Expected a depleted camp wallet");
            }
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
        RunResultPanel panel = new RunResultPanel(result, scratch.resolve("data/climb-scores.txt").toFile(), () -> {});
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
    public void showResult(ClimbRun active) { throw new IllegalStateException("Unexpected result"); }
    /** Surfaces map errors to the gallery caller. */
    @Override
    public void showMapError(String message) { throw new IllegalStateException(message); }
}
