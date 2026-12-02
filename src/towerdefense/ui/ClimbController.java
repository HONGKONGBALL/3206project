/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Connects the climb's run stages to their battle and choice screens.
 */
package towerdefense.ui;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import towerdefense.climb.run.Camp;
import towerdefense.climb.run.CampOffer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.Door;
import towerdefense.climb.run.Relic;
import towerdefense.climb.run.RunConfig;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.ConfigFormatException;

/** Connects an EDT-owned choice screen to each run decision. */
final class ClimbController {
    private final ClimbScreens frame;
    private final File root;
    private final DoorThumbnails thumbnails;
    private ClimbRun run;
    private final Long seed;

    ClimbController(ClimbScreens frame, File root) {
        this(frame, root, null, null);
    }

    ClimbController(ClimbScreens frame, File root, ClimbRun run) {
        this(frame, root, run, null);
    }

    ClimbController(ClimbScreens frame, File root, ClimbRun run, Long seed) {
        this.seed = seed;
        this.run = run;
        this.thumbnails = new DoorThumbnails(root);
        this.frame = frame;
        this.root = root;
    }

    ClimbRun currentRun() { return run; }

    void showDifficulty() {
        List<RunCard> cards = new ArrayList<>();
        for (Difficulty level : Difficulty.values()) {
            String text = level.getLives() + " lives\n" + Math.round(100 * level.getHpFactor())
                    + "% enemy HP\n" + Math.round(100 * level.getShardFactor()) + "% shards\n"
                    + Math.round(100 * level.getScoreFactor()) + "% score";
            cards.add(new RunCard(Sprite.ICON_LIVES, level.getTitle(), text, true, () -> {
                run = new ClimbRun(level, seed == null ? System.nanoTime() : seed.longValue(), root);
                showDoors();
            }));
        }
        frame.showChoice(new ChoicePanel("Choose a difficulty", "", cards));
    }

    private String status() {
        int lives = run.getLives();
        int shards = run.getShards();
        return run.getDifficulty().getTitle() + "   ·   " + lives + (lives == 1 ? " life" : " lives")
                + "   ·   " + shards + (shards == 1 ? " shard" : " shards");
    }

    private void showDoors() {
        List<RunCard> cards = new ArrayList<>();
        try {
            for (Door door : run.getDoors()) {
                int index = cards.size();
                cards.add(new RunCard(door.getOmen().getIcon(), thumbnails.get(door.getMapName()),
                        door.getMapName(), door.getOmen().getTitle() + " · +" + door.getOmen().getBonus() + " shards",
                        door.getBattleStats() + "\n" + door.getOmen().getDescription(),
                        true, () -> startBattle(index)));
            }
        } catch (IOException | ConfigFormatException e) {
            frame.showMapError(e.getMessage());
            return;
        }
        frame.showChoice(new ChoicePanel("Floor " + run.getFloor() + " · Choose a door", status(), cards));
    }

    private void startBattle(int index) {
        try {
            World world = run.enterDoor(index);
            frame.showClimbBattle(world, run, victory -> showStage());
        } catch (IOException | ConfigFormatException e) {
            frame.showMapError(e.getMessage());
        }
    }

    void showStage() {
        switch (run.getStage()) {
            case DOORS -> showDoors();
            case SPOILS -> showSpoils();
            case BLUEPRINT -> showBlueprints();
            case CAMP -> showCamp();
            case RESULT -> frame.showResult(run, root);
            default -> throw new IllegalStateException("Expected a run choice.");
        }
    }

    private void showSpoils() {
        List<RunCard> cards = new ArrayList<>();
        for (Relic relic : run.getSpoils()) {
            int index = cards.size();
            cards.add(new RunCard(relic.getIcon(), relic.getTitle(), relic.getDescription(), true,
                    () -> advance(() -> run.takeSpoils(index))));
        }
        ChoicePanel panel = new ChoicePanel("Floor spoils", status(), cards);
        panel.action("S", "Skip · +" + run.getSkipGain() + " shards (S)", true, () -> advance(run::skipSpoils));
        frame.showChoice(panel);
    }

    private void showBlueprints() {
        List<RunCard> cards = new ArrayList<>();
        for (TowerType type : run.getBlueprints()) {
            int index = cards.size();
            cards.add(new RunCard(type.getTurretSprite(), type.getDisplayName(), blueprintText(type),
                    true, () -> advance(() -> run.takeBlueprint(index))));
        }
        frame.showChoice(new ChoicePanel("Choose a blueprint", status(), cards));
    }

    private void showCamp() {
        List<RunCard> cards = new ArrayList<>();
        Camp camp = run.getCamp();
        for (int i = 0; i < 3; i++) cards.add(shopCard(camp, i));
        cards.add(new RunCard(Sprite.ICON_LIVES, "Mend · " + camp.getMendPrice(), "Restore " + RunConfig.MEND_LIVES + " lives.",
                camp.canMend(), () -> advance(run::mend)));
        ChoicePanel panel = new ChoicePanel("Camp · Prices in shards", status(), cards);
        panel.action("R", "Reroll · " + RunConfig.REROLL_PRICE + " shards (R)", camp.canReroll(), () -> advance(run::reroll));
        panel.action("ENTER", "Continue (Enter)", true, () -> advance(run::leaveCamp));
        frame.showChoice(panel);
    }

    private RunCard shopCard(Camp camp, int index) {
        Optional<CampOffer> item = camp.getOffer(index);
        if (camp.isSold(index) || item.isEmpty()) {
            return new RunCard(Sprite.RELIC_CHEST, camp.isSold(index) ? "Sold" : "Empty", "", false, () -> {});
        }
        CampOffer offer = item.get();
        Relic relic = offer.getRelic();
        TowerType tower = offer.getBlueprint();
        String title = relic == null ? tower.getDisplayName() : relic.getTitle();
        return new RunCard(relic == null ? tower.getTurretSprite() : relic.getIcon(),
                title + " · " + offer.getPrice(), relic == null ? blueprintText(tower) : relic.getDescription(),
                camp.canBuy(index), () -> advance(() -> run.buy(index)));
    }

    private String blueprintText(TowerType type) {
        return "Unlock for this run. Build for " + type.getCost() + " gold.";
    }

    private void advance(Runnable action) {
        action.run();
        showStage();
    }
}
