/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Moves keyboard focus through the wave preview and back to battle.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.util.Collections;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.core.GameState;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;

/** Keyboard traversal of the current wave's spawn groups. */
final class PreviewFocus {
    private static final List<String> ABILITIES = List.of(
            "Goblin · Marches along its lane.", "Dire Wolf · Runs in tight packs.",
            "Shaman · Heals nearby allies.", "Elder Treant · Regenerates health.",
            "Raider · Armor reduces each direct hit.", "Snow Stalker · Immune to movement control.",
            "Shieldbearer · Shield refills between hits.", "Frost Giant · Freezes nearby towers.",
            "Imp · Attacks in swarms.", "Magma Blob · Splits into two Bloblings.",
            "Blobling · Continues on its parent's lane.", "Wraith · Alternates solid and phased.",
            "Magma Colossus · Splits into two Blobs.", "Spire Warden · Summons Wraiths and enrages at half health.");
    private final World world;
    private final WavePreview preview;
    private final GamePanel map;
    private final SidePanel side;
    private final JPanel battle;
    private Component origin;
    private int wave;
    private int index = -1;

    PreviewFocus(World world, WavePreview preview, GamePanel map, SidePanel side, JPanel battle) {
        this.world = world;
        this.preview = preview;
        this.map = map;
        this.side = side;
        this.battle = battle;
        battle.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, Collections.emptySet());
        battle.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, Collections.emptySet());
        preview.setFocusable(true);
        bind(battle, "TAB", () -> move(1), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        bind(battle, "shift TAB", () -> move(-1), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        bind(preview, "ESCAPE", this::leave, JComponent.WHEN_FOCUSED);
        bind(preview, "SPACE", () -> { leave(); map.startWave(); }, JComponent.WHEN_FOCUSED);
        bind(preview, "F", side::toggleSpeed, JComponent.WHEN_FOCUSED);
    }

    private void bind(JComponent target, String stroke, Runnable action, int scope) {
        target.registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke(stroke), scope);
    }

    void move(int step) {
        synchronized (world) {
            if (world.getState() != GameState.BUILD && world.getState() != GameState.WAVE) return;
            int current = world.getCurrentWave();
            List<SpawnGroup> groups = world.getWaveGroups(current + (world.getState() == GameState.BUILD ? 1 : 0));
            if (groups.isEmpty()) return;
            if (index < 0) {
                origin = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                index = step > 0 ? 0 : groups.size() - 1;
                wave = current;
                preview.requestFocusInWindow();
            } else {
                index += step;
            }
            if (index < 0 || index >= groups.size()) {
                leave();
                return;
            }
            Form form = (Form) groups.get(index).getType();
            preview.highlight(index);
            side.showMessage(ABILITIES.get(form.ordinal()));
        }
    }

    void waveChanged() {
        if (index >= 0 && wave != world.getCurrentWave()) leave();
    }

    void leave() {
        index = -1;
        preview.highlight(-1);
        Component target = origin != null && origin.isShowing() && SwingUtilities.isDescendingFrom(origin, battle)
                ? origin : map;
        target.requestFocusInWindow();
        origin = null;
        side.showBuildHint();
    }
}
