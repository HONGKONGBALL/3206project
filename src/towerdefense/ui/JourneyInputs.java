/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Operates the shipping buttons and map menus with Swing input events.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import towerdefense.climb.run.CommandRecord;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.World;
import towerdefense.entity.tower.TowerType;

final class JourneyInputs {
    private JourneyInputs() { }

    static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) layout((Container) child);
        }
    }

    static void shortcut(JComponent panel, String stroke) {
        java.awt.event.ActionListener action = panel.getActionForKeyStroke(KeyStroke.getKeyStroke(stroke));
        if (action == null) throw new IllegalStateException("Missing shortcut " + stroke);
        action.actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, stroke));
    }

    static void clickButton(JPanel screen, String caption) {
        layout(screen);
        for (Component part : screen.getComponents()) {
            if (part instanceof AbstractButton && ((AbstractButton) part).getText().equals(caption)
                    && part.isVisible() && part.isEnabled()) {
                click(part, part.getWidth() / 2, part.getHeight() / 2, MouseEvent.BUTTON1);
                return;
            }
        }
        throw new IllegalStateException("Missing button " + caption);
    }

    static void enterName(JPanel screen, String text) {
        for (Component part : screen.getComponents()) {
            if (part instanceof JTextField && part.isVisible()) {
                JTextField editor = (JTextField) part;
                editor.selectAll();
                for (char letter : text.toCharArray()) {
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(editor,
                            new KeyEvent(editor, KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, letter));
                }
                if (!text.equals(editor.getText())) throw new IllegalStateException("Name editor dropped input.");
                editor.postActionEvent();
                return;
            }
        }
        throw new IllegalStateException("Qualifying name editor missing.");
    }

    private static void key(GamePanel map, int code) {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(map,
                new KeyEvent(map, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
    }

    /** Dispatches a mouse press and release at the given component coordinates. */
    static void click(Component part, int x, int y, int button) {
        for (int id : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED)) {
            part.dispatchEvent(new MouseEvent(part, id, 0, 0, x, y, x, y, 1, false, button));
        }
    }

    private static void tile(GamePanel map, World world, List<String> args, int field) {
        double size = world.getMap().tilePixels();
        int x = (int) ((Integer.parseInt(args.get(field)) + 0.5) * size);
        int y = (int) ((Integer.parseInt(args.get(field + 1)) + 0.5) * size);
        click(map, x, y, MouseEvent.BUTTON1);
    }

    static void battle(GamePanel map, World world, CommandRecord command) {
        List<String> args = command.getArguments();
        // Dismiss any tower detail left open after an upgrade before selecting another site.
        click(map, 0, 0, MouseEvent.BUTTON3);
        switch (command.getAction()) {
            case BUILD -> {
                tile(map, world, args, 1);
                int slot = world.getBuildTypes().indexOf(TowerType.valueOf(args.get(0)));
                if (slot < 0) throw new IllegalStateException("Tower blueprint unavailable.");
                key(map, KeyEvent.VK_1 + slot);
            }
            case UPGRADE -> { tile(map, world, args, 0); key(map, KeyEvent.VK_U); }
            case MASTER -> {
                tile(map, world, args, 0);
                int slot = world.getTowerActions().masteryChoices(map.getSelectedTower()).indexOf(Mastery.valueOf(args.get(2)));
                if (slot < 0) throw new IllegalStateException("Mastery unavailable.");
                key(map, slot == 0 ? KeyEvent.VK_Q : KeyEvent.VK_E);
            }
            case FUSE -> {
                tile(map, world, args, 0);
                key(map, KeyEvent.VK_M);
                tile(map, world, args, 2);
                key(map, KeyEvent.VK_ENTER);
            }
            case CALL -> key(map, KeyEvent.VK_SPACE);
            default -> throw new IllegalArgumentException("Unexpected policy action " + command.getAction());
        }
    }
}
