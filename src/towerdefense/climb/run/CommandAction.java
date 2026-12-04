/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Defines the battle inputs accepted by both interactive play and replay.
 */
package towerdefense.climb.run;

import java.io.IOException;
import java.util.List;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.exception.InvalidActionException;

/** A recorded run choice or a queued battle action. */
public enum CommandAction {
    DIFFICULTY((run, args) -> { }),
    DOOR((run, args) -> run.enterDoor(number(args, 0))),
    SPOILS((run, args) -> run.takeSpoils(number(args, 0))),
    SKIP((run, args) -> run.skipSpoils()),
    BLUEPRINT((run, args) -> run.takeBlueprint(number(args, 0))),
    BUY((run, args) -> run.buy(number(args, 0))),
    MEND((run, args) -> run.mend()),
    REROLL((run, args) -> run.reroll()),
    CONTINUE((run, args) -> run.leaveCamp()),
    BUILD((world, commands, args) -> world.placeTower(TowerType.valueOf(args.get(0)), number(args, 1), number(args, 2))),
    UPGRADE((world, commands, args) -> world.upgradeTower(tower(world, args, 0))),
    MASTER((world, commands, args) -> world.masterTower(tower(world, args, 0), Mastery.valueOf(args.get(2)))),
    FUSE((world, commands, args) -> world.fuseTowers(tower(world, args, 0), tower(world, args, 2))),
    SELL((world, commands, args) -> world.sellTower(tower(world, args, 0))),
    TARGET((world, commands, args) -> {
        Tower tower = tower(world, args, 0);
        if (!tower.hasTargetModes()) throw new InvalidActionException("This tower uses automatic targeting.");
        tower.cycleTargeting();
    }),
    TRAP((world, commands, args) -> {
        var cell = new java.awt.Point(number(args, 0), number(args, 1));
        for (var trap : world.getMap().traps()) {
            if (trap.contains(cell) && trap.cooldown() == 0 && world.getState() == GameState.WAVE) {
                trap.fire(world);
                return;
            }
        }
        throw new InvalidActionException("Select a ready trap during combat.");
    }),
    CALL((world, commands, args) -> {
        if (world.getState() != GameState.BUILD) throw new InvalidActionException("The wave has already started.");
        world.startNextWave();
    }),
    PAUSE((world, commands, args) -> world.togglePause()),
    SPEED((world, commands, args) -> commands.toggleSpeed()),
    MUSIC((world, commands, args) -> commands.toggleMusic());

    private final Choice choice;
    private final Battle battle;

    CommandAction(Choice choice) { this.choice = choice; battle = null; }
    CommandAction(Battle battle) { this.battle = battle; choice = null; }

    boolean inBattle() { return battle != null; }

    void applyBattle(World board, RunCommands commands, List<String> args) throws GameException {
        battle.apply(board, commands, args);
    }

    void applyChoice(ClimbRun run, List<String> args) throws GameException, IOException {
        choice.apply(run, args);
    }

    private static int number(List<String> args, int index) { return Integer.parseInt(args.get(index)); }

    private static Tower tower(World world, List<String> args, int index) throws InvalidActionException {
        Tower tower = world.getTowerAt(number(args, index), number(args, index + 1));
        if (tower == null) throw new InvalidActionException("Select a tower on the map.");
        return tower;
    }

    private interface Choice {
        void apply(ClimbRun run, List<String> args) throws GameException, IOException;
    }

    private interface Battle {
        void apply(World world, RunCommands commands, List<String> args) throws GameException;
    }
}
