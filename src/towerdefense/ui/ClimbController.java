/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Coordinates battles and choices in a Tower Climb run.
 */
package towerdefense.ui;

import java.util.List;
import javax.swing.Timer;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.map.GameMap;
import towerdefense.rogue.FloorOption;
import towerdefense.rogue.Relic;
import towerdefense.rogue.RunState;

/** Moves one run from its first door to its final result on the EDT. */
final class ClimbController {
    private final GameFrame frame;
    private final GameMap map;
    private final RunState run;
    private FloorOption door;

    ClimbController(GameFrame frame, GameMap map, List<String> mapNames) {
        this.frame = frame;
        this.map = map;
        run = new RunState(System.nanoTime(), mapNames);
    }

    void showDoors() {
        List<FloorOption> doors = run.nextDoors();
        String header = "Floor " + run.getFloor() + " of " + GameConfig.ROGUE_FLOORS + " — choose a door";
        frame.showChoice(header, doors, run, index -> startBattle(doors.get(index)));
    }

    private void startBattle(FloorOption chosen) {
        door = chosen;
        World world = run.createWorld(door, map);
        frame.showClimbBattle(world, run, victory -> finishBattle(world, victory));
    }

    private void finishBattle(World world, boolean victory) {
        synchronized (world) {
            if (victory) {
                run.floorCleared(world, door);
            } else {
                run.floorLost(world);
            }
        }
        Timer delay = new Timer(GameConfig.CLIMB_END_DELAY_MS, event -> afterBattle());
        delay.setRepeats(false);
        delay.start();
    }

    private void afterBattle() {
        if (run.isOver()) {
            frame.showResult(run);
            return;
        }
        List<Relic> choices = run.relicChoices();
        if (choices.isEmpty()) {
            showDoors();
        } else {
            frame.showChoice("Choose a relic", choices, run, index -> {
                run.addRelic(choices.get(index));
                showDoors();
            });
        }
    }
}
