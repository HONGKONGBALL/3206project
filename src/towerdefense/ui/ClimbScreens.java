/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Hosts the run controller's choice, battle and result screens.
 */
package towerdefense.ui;

import java.io.File;
import java.util.function.Consumer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.core.World;

/** The run screens and simulation lifecycle owned by the window. */
interface ClimbScreens {
    void showChoice(ChoicePanel panel);
    void showClimbBattle(World world, ClimbRun run, Consumer<Boolean> ended);
    void showResult(ClimbRun run, File root);
    void showMapError(String message);
}
