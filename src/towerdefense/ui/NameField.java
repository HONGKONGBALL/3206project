/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies the editable player name in campaign and climb results.
 */
package towerdefense.ui;

import java.awt.im.InputMethodRequests;
import javax.swing.JTextField;

/** Offers input-method geometry while the name editor is on screen. */
final class NameField extends JTextField {
    private static final long serialVersionUID = 1L;

    NameField() { super("Player"); }

    @Override
    public InputMethodRequests getInputMethodRequests() {
        return isShowing() ? super.getInputMethodRequests() : null;
    }
}
