package towerdefense.climb.sim;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import towerdefense.climb.run.*;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.World;
import towerdefense.test.BattleLedger;

/** Captures the ordinary Calm door on seed zero and replays the accepted inputs through both clocks. */
public final class MillReplay {
    private static final String META = "\t" + BuildIdentity.LABEL + "\t" + BuildIdentity.MANIFEST;
    private static String stamp(CommandRecord r) {
        return String.join("\t", "" + r.getTick(), "" + r.getSequence(), "" + r.getFloor(), "" + r.getWave(),
                r.getPhase(), r.getAction().name(), String.join(" ", r.getArguments()));
    }

    private static ClimbRun start() throws Exception {
        ClimbRun run = ClimbRun.simulation(Difficulty.KNIGHT, 0);
        Door door = run.getDoors().getFirst();
        if (door.getOmen() != Omen.CALM || !door.getMapName().equals("Mill Stream"))
            throw new AssertionError("Unexpected initial door");
        run.enterDoor(0);
        return run;
    }

    private static List<CommandRecord> loadCommands(Path path) throws Exception {
        List<CommandRecord> commands = new ArrayList<>();
        for (String line : Files.readAllLines(path).stream().skip(1).toList()) {
            String[] fields = line.split("\t", -1);
            if (fields.length != 9 || !line.endsWith(META)) throw new AssertionError("Command manifest differs");
            commands.add(new CommandRecord(Long.parseLong(fields[0]), Integer.parseInt(fields[1]),
                    Integer.parseInt(fields[2]), Integer.parseInt(fields[3]), fields[4],
                    CommandAction.valueOf(fields[5]), fields[6].isEmpty() ? List.of() : List.of(fields[6].split(" "))));
        }
        return commands;
    }

    private static String replay(List<CommandRecord> commands, boolean useGameLoop, ClimbRun reference) throws Exception {
        ClimbRun run = start();
        long end = reference.getCommands().getTick();
        World world = run.getWorld();
        RunCommands inputs = run.getCommands();
        GameLoop loop = new GameLoop(world, () -> {}, inputs);
        StringWriter buffer = new StringWriter();
        BattleLedger ledger = new BattleLedger(world, new PrintWriter(buffer));
        int next = inputs.getHistory().size();
        while (run.getStage() == RunStage.BATTLE && inputs.getTick() < end) {
            while (next < commands.size() && commands.get(next).getTick() == inputs.getTick()) {
                CommandRecord r = commands.get(next++);
                inputs.enqueue(r.getAction(), error -> {
                    if (!error.isEmpty()) throw new AssertionError(error);
                    ledger.input(r.getAction().name() + " " + String.join(" ", r.getArguments()));
                }, r.getArguments().toArray(String[]::new));
            }
            if (useGameLoop) loop.stepWorld();
            else world.update(GameConfig.STEP);
        }
        if (!inputs.getHistory().stream().map(MillReplay::stamp).toList().equals(commands.stream().map(MillReplay::stamp).toList())
                || inputs.getTick() != end || run.getStage() != RunStage.SPOILS || world.getStats().getWavesCleared() != 4
                || run.getFloorsCleared() != 1 || run.getLives() != reference.getLives()
                || run.getShards() != reference.getShards() || run.getScore() != reference.getScore()
                || !run.getSpoils().equals(reference.getSpoils()))
            throw new AssertionError("Command stamps or endpoint differ");
        return buffer.toString();
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        ClimbRun original = start();
        StringWriter baseline = new StringWriter();
        new FixedMapChecks(original, new PrintWriter(baseline)).play();
        List<CommandRecord> commands = original.getCommands().getHistory();
        List<String> saved = new ArrayList<>();
        saved.add("tick\tsequence\tfloor\twave\tphase\taction\targuments\tfixtureLabel\tstatManifest");
        for (CommandRecord command : commands) saved.add(stamp(command) + META);
        Path commandFile = out.resolve("mill-commands.tsv");
        Files.write(commandFile, saved);
        List<String> result = new ArrayList<>();
        result.add("clock\tseed\tmap\tomen\tcommands\tendTick\tstage\twaves\tlives\tshards\tevents\teventFileSha256\tfixtureLabel\tstatManifest");
        for (String clock : List.of("game-loop", "headless")) {
            long end = original.getCommands().getTick();
            String events = replay(loadCommands(commandFile), clock.equals("game-loop"), original);
            if (!events.equals(baseline.toString())) throw new AssertionError(clock + " differs from policy transcript");
            List<String> lines = events.lines().toList();
            Path path = out.resolve("mill-" + clock + ".tsv");
            try (var writer = Files.newBufferedWriter(path)) {
                writer.write(lines.getFirst() + "\tfixtureLabel\tstatManifest\n");
                for (String line : lines.subList(1, lines.size())) writer.write(line + META + "\n");
            }
            String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path)));
            result.add(clock + "\t0\tMill Stream\tCALM\t" + commands.size() + "\t" + end + "\tSPOILS\t4\t"
                    + original.getLives() + "\t" + original.getShards() + "\t" + (lines.size()-1) + "\t" + sha + META);
        }
        Files.write(out.resolve("mill-replay.tsv"), result);
    }
}
