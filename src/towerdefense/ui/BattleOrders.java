/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Places EDT input in the run's fixed-step command queue.
 */
package towerdefense.ui;

import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.core.World;

/** Routes climb decisions through the replayable simulation drain. */
final class BattleOrders {
    private final World world;
    private final ClimbRun run;
    private final Consumer<String> message;

    BattleOrders(World world, ClimbRun run, Consumer<String> message) {
        this.world = world;
        this.run = run;
        this.message = message;
    }

    void send(CommandAction action, String success, Object... args) {
        submit(action, () -> message.accept(success), args);
    }

    void submit(CommandAction action, Runnable success, Object... args) {
        String[] fields = Arrays.stream(args).map(Object::toString).toArray(String[]::new);
        synchronized (world) {
            run.getCommands().enqueue(action, problem -> SwingUtilities.invokeLater(() -> {
                if (problem.isEmpty()) success.run();
                else message.accept(problem);
            }), fields);
        }
    }
}
