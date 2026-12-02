/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Inspects spawn groups with the mouse or keyboard and restores battle focus.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;

final class PreviewFocus {
    private static final List<String> ABILITIES = List.of(
            "Goblin · Marches along its lane.", "Dire Wolf · Runs in tight packs.",
            "Shaman · Heals nearby allies.", "Elder Treant · Regenerates health.",
            "Raider · Armor reduces each direct hit.", "Snow Stalker · Immune to slow, freeze and stun.",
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
    private int previewWave;
    private int index = -1;
    private int hover = -1;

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
        bind(preview, "SPACE", () -> {
            synchronized (world) {
                if (side.canCall()) { leave(); map.startWave(); }
            }
        }, JComponent.WHEN_FOCUSED);
        bind(preview, "F", side::toggleSpeed, JComponent.WHEN_FOCUSED);
        MouseAdapter pointer = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                synchronized (world) {
                    hover = preview.cellAt(event.getX(), event.getY());
                    previewWave = preview.waveNumber();
                    refreshHighlight();
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                synchronized (world) { hover = -1; refreshHighlight(); }
            }
        };
        preview.addMouseMotionListener(pointer);
        preview.addMouseListener(pointer);
        preview.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) { if (index >= 0) cancel(); }
        });
    }

    private void bind(JComponent target, String stroke, Runnable action, int scope) {
        target.registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke(stroke), scope);
    }

    void move(int step) {
        synchronized (world) {
            List<SpawnGroup> groups = preview.groups();
            if (groups.isEmpty()) return;
            hover = -1;
            if (index < 0) {
                origin = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                index = step > 0 ? 0 : groups.size() - 1;
                wave = world.getCurrentWave();
                previewWave = preview.waveNumber();
                if (preview.isShowing()) preview.requestFocusInWindow();
            } else {
                index += step;
            }
            if (index < 0 || index >= groups.size()) leave();
            else refreshHighlight();
        }
    }

    private void refreshHighlight() {
        int item = hover >= 0 ? hover : index;
        List<SpawnGroup> groups = preview.groups();
        if (item >= groups.size()) item = -1;
        preview.highlight(item);
        side.inspect(item < 0 ? null : ABILITIES.get(((Form) groups.get(item).getType()).ordinal()));
    }

    void waveChanged() {
        if (index >= 0 && (wave != world.getCurrentWave() || previewWave != preview.waveNumber())) leave();
        else if (hover >= 0 && previewWave != preview.waveNumber()) {
            previewWave = preview.waveNumber();
            refreshHighlight();
        }
    }

    void cancel() {
        index = -1;
        hover = -1;
        origin = null;
        preview.highlight(-1);
        side.inspect(null);
    }

    void leave() {
        Component target = origin != null && origin.isShowing() && origin.isEnabled()
                && SwingUtilities.isDescendingFrom(origin, battle) ? origin : map;
        cancel();
        if (target.isShowing()) target.requestFocusInWindow();
    }
}
