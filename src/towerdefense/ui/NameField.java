/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Supplies the editable player name in campaign and climb results.
 */
package towerdefense.ui;

import javax.swing.JTextField;

/** Collects a player name from ordinary typed characters. */
final class NameField extends JTextField {
    private static final long serialVersionUID = 1L;

    NameField() {
        super("Player");
        enableInputMethods(false);
    }
}
