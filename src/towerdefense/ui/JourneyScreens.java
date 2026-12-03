/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Follows a competent player's command ledger through the shipping Swing card deck.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.ClimbLaunch;
import towerdefense.climb.run.CommandRecord;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunConfig;
import towerdefense.climb.run.RunStage;
import towerdefense.climb.sim.JourneyPolicy;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.core.SpawnGroup;
import towerdefense.entity.Sprite;
import towerdefense.io.ClimbScore;
import towerdefense.io.MapLoader;
import towerdefense.io.WaveLoader;
import towerdefense.map.GameMap;

/** Exercises the same controller, game cards, command queue and simulation step used by the window. */
public final class JourneyScreens {
    private static final String NAME = "Journey";
    private final File root;
    private final ClimbRun reference;
    private final List<Integer> floors = new ArrayList<>();
    private GameContent game;
    private MusicPlayer music;
    private String lastState;
    private final Set<String> observed = new HashSet<>();
    private static final Path STATE = Path.of("music-state.txt");
    private static final FileTime MARK = FileTime.fromMillis(1_000_000_000L);

    private JourneyScreens(File root, ClimbRun reference) {
        this.root = root;
        this.reference = reference;
    }

    /** Starts on a fresh score table, wins a climb and checks the saved result in a fresh controller. */
    public static void run(File root) throws Exception {
        ClimbRun reference = JourneyPolicy.firstWin(Difficulty.SQUIRE);
        System.out.println("Competent " + reference.getDifficulty() + " seed " + reference.getSeed());
        JourneyScreens journey = new JourneyScreens(root, reference);
        try {
            Sprite.loadAll(new File(root, GameConfig.SPRITE_DIR));
            journey.play();
            require(journey.observed.equals(Set.of("battle", "greenwood", "frostpass", "cinder", "boss", "camp")),
                    "Missing browser music cue: " + journey.observed);
            require(Files.isRegularFile(Path.of(GameConfig.CLIMB_SCORE_FILE)), "Missing writable score table");
            journey.verifyRestart();
            System.out.println("Floors reached: " + journey.floors);
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                if (journey.game != null) journey.game.close();
            });
        }
    }

    private void start() throws Exception {
        GameMap map = MapLoader.load(new File(root, GameConfig.LEVEL_FILE));
        List<SpawnGroup> groups = WaveLoader.load(new File(root, GameConfig.WAVE_FILE));
        SwingUtilities.invokeAndWait(() -> {
            if (game != null) game.close();
            music = MusicPlayer.forLaunch(root);
            lastState = null;
            game = new GameContent(map, groups, root, music, reference.getSeed(), false);
            selectDifficulty(game, this::music, reference.getDifficulty(), reference.getSeed());
        });
    }

    /** Starts the production Swing seed path and returns its run at the first door choice. */
    public static ClimbRun seededLaunch(ClimbLaunch launch, Difficulty difficulty) throws Exception {
        long seed = launch.seed().orElseThrow();
        GameMap map = MapLoader.load(new File(GameConfig.LEVEL_FILE));
        List<SpawnGroup> groups = WaveLoader.load(new File(GameConfig.WAVE_FILE));
        ClimbRun[] result = new ClimbRun[1];
        SwingUtilities.invokeAndWait(() -> {
            MusicPlayer music = MusicPlayer.silent(new File(GameConfig.MUSIC_DIR));
            GameContent content = new GameContent(map, groups, new File("."), music, seed, false);
            try {
                selectDifficulty(content, cue -> checkMusic(music, cue), difficulty, seed);
                result[0] = content.currentRun();
            } finally {
                content.close();
            }
        });
        return result[0];
    }

    private static void selectDifficulty(GameContent game, Consumer<String> cue, Difficulty level, long seed) {
        game.setSize(game.getPreferredSize());
        game.showTitle();
        require(game.screen() instanceof TitlePanel, "Expected title");
        cue.accept(GameConfig.BATTLE_TRACK);
        JourneyInputs.layout(game);
        JourneyInputs.clickButton(game.screen(), "Tower Climb");
        require(game.screen() instanceof ChoicePanel, "Expected difficulty cards");
        cue.accept("camp");
        JourneyInputs.shortcut(game.screen(), Integer.toString(level.ordinal() + 1));
        require(game.currentRun().getSeed() == seed, "Interactive seed mismatch");
        cue.accept("camp");
    }

    private void play() throws Exception {
        start();
        List<CommandRecord> plan = reference.getCommands().getHistory();
        for (int i = 1; i < plan.size(); i++) {
            CommandRecord next = plan.get(i);
            SwingUtilities.invokeAndWait(() -> advance(next.getTick()));
            // The terminal world listener posts its screen transition to the EDT before the next input.
            SwingUtilities.invokeAndWait(() -> apply(next));
        }
        SwingUtilities.invokeAndWait(() -> advance(reference.getCommands().getTick()));
        SwingUtilities.invokeAndWait(() -> {
            ClimbRun run = game.currentRun();
            require(floors.size() == RunConfig.floors() && run.getSeed() == reference.getSeed() && run.isVictory()
                    && run.getScore() == reference.getScore(), "Summit or score differs from the policy run");
            require(game.screen() instanceof RunResultPanel, "Expected summit result");
            music("camp");
            JourneyInputs.enterName(game.screen(), NAME);
            verifyRanking();
            JourneyInputs.clickButton(game.screen(), "Back to title");
            require(game.screen() instanceof TitlePanel, "Return to title failed");
            music(GameConfig.BATTLE_TRACK);
        });
    }

    private void verifyRestart() throws Exception {
        start();
        SwingUtilities.invokeAndWait(() -> {
            JourneyInputs.shortcut(game.screen(), "1");
            ClimbRun run = game.currentRun();
            BorderLayout layout = (BorderLayout) game.screen().getLayout();
            ((GamePanel) layout.getLayoutComponent(BorderLayout.CENTER)).startWave();
            while (run.getStage() == RunStage.BATTLE) game.stepBattle();
        });
        SwingUtilities.invokeAndWait(() -> {
            require(game.screen() instanceof RunResultPanel, "Expected fresh run result");
            verifyRanking();
        });
    }

    private void verifyRanking() {
        List<ClimbScore> ranking = ((RunResultPanel) game.screen()).displayedScores();
        require(ranking.size() == 1, "Expected exactly one recorded score");
        ClimbScore entry = ranking.get(0);
        require(NAME.equals(entry.getName()) && entry.getScore() == reference.getScore()
                && entry.getFloors() == reference.getFloorsCleared()
                && entry.getDifficulty() == reference.getDifficulty(), "Saved result differs on the leaderboard");
    }

    private void advance(long tick) {
        ClimbRun run = game.currentRun();
        while (run.getCommands().getTick() < tick) {
            require(run.getStage() == RunStage.BATTLE, "Clock held at " + run.getCommands().getTick());
            World world = run.getWorld();
            synchronized (world) {
                GameState previous = world.getState();
                game.stepBattle();
                if (world.getState() != previous) checkBattleMusic();
            }
        }
        require(run.getCommands().getTick() == tick, "Missed policy input tick");
    }

    private void checkBattleMusic() {
        JPanel battle = game.screen();
        BorderLayout layout = (BorderLayout) battle.getLayout();
        ((SidePanel) layout.getLayoutComponent(BorderLayout.EAST)).refresh();
        ClimbRun run = game.currentRun();
        World world = run.getWorld();
        synchronized (world) {
            if (world.getState() == GameState.VICTORY || world.getState() == GameState.GAME_OVER) {
                music("camp");
            } else if (world.getState() == GameState.WAVE && world.getWaveGroups(world.getCurrentWave()).stream()
                    .anyMatch(group -> group.getType().isBoss())) {
                music("boss");
            } else {
                String[] cues = {"greenwood", "frostpass", "cinder", "boss"};
                music(cues[run.getAct().ordinal()]);
            }
        }
    }

    private void apply(CommandRecord expected) {
        ClimbRun run = game.currentRun();
        int before = run.getCommands().getHistory().size();
        JPanel screen = game.screen();
        JourneyInputs.layout(game);
        if (run.getStage() == RunStage.BATTLE) {
            BorderLayout layout = (BorderLayout) screen.getLayout();
            GamePanel map = (GamePanel) layout.getLayoutComponent(BorderLayout.CENTER);
            synchronized (run.getWorld()) {
                JourneyInputs.battle(map, run.getWorld(), expected);
                run.getCommands().drain();
            }
            checkBattleMusic();
        } else {
            require(screen instanceof ChoicePanel, "Expected choice for " + expected.getAction());
            String key;
            switch (expected.getAction()) {
                case DOOR, SPOILS, BLUEPRINT, BUY -> key = Integer.toString(Integer.parseInt(expected.getArguments().get(0)) + 1);
                case SKIP -> key = "S";
                case MEND -> key = "4";
                case REROLL -> key = "R";
                case CONTINUE -> key = "ENTER";
                default -> throw new IllegalStateException("Unexpected choice " + expected.getAction());
            }
            music("camp");
            JourneyInputs.shortcut(screen, key);
            if (run.getStage() == RunStage.BATTLE) {
                require(run.getFloor() == floors.size() + 1, "Floor progression skipped");
                floors.add(run.getFloor());
                checkBattleMusic();
            }
        }
        List<CommandRecord> actual = run.getCommands().getHistory();
        require(actual.size() == before + 1, "Input not accepted: " + expected.getAction() + expected.getArguments());
        CommandRecord last = actual.get(actual.size() - 1);
        require(last.getTick() == expected.getTick() && last.getSequence() == expected.getSequence()
                && last.getFloor() == expected.getFloor() && last.getWave() == expected.getWave()
                && last.getPhase().equals(expected.getPhase()) && last.getAction() == expected.getAction()
                && last.getArguments().equals(expected.getArguments()), "Command ledger diverged at tick " + expected.getTick());
    }

    private void music(String expected) {
        checkMusic(music, expected);
        observed.add(expected);
        String state = expected + " " + music.isMuted() + "\n";
        try {
            require(Files.readString(STATE).equals(state), "Incorrect browser cue for " + expected);
            if (state.equals(lastState)) {
                require(Files.getLastModifiedTime(STATE).equals(MARK), "Repeated browser write for " + expected);
            } else {
                Files.setLastModifiedTime(STATE, MARK);
                lastState = state;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void checkMusic(MusicPlayer music, String expected) {
        require(expected.equals(music.getWantedTrack()), "Expected music " + expected + ", got " + music.getWantedTrack());
    }

    private static void require(boolean condition, String problem) {
        if (!condition) throw new IllegalStateException(problem);
    }
}
