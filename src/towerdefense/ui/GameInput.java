/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Configures input dispatch for the game screens and their dialogs.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.Container;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

/** Routes game controls and player names through ordinary mouse and keyboard events. */
public final class GameInput {
    private GameInput() { }

    static void disableMethods(Component component) {
        component.enableInputMethods(false);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) disableMethods(child);
        }
    }

    /** Shows a loading error using the same input policy as the game window. */
    public static void showError(Component owner, String message, String title) {
        JOptionPane pane = new JOptionPane(message, JOptionPane.ERROR_MESSAGE);
        JDialog dialog = pane.createDialog(owner, title);
        disableMethods(dialog);
        dialog.setVisible(true);
        dialog.dispose();
    }
}
