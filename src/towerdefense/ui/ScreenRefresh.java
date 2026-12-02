/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Refreshes the changed Swing screen and its hosting window on the EDT.
 */
package towerdefense.ui;

import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;

final class ScreenRefresh {
    private ScreenRefresh() { }

    static void refresh(JComponent screen) {
        screen.revalidate();
        screen.repaint();
        JRootPane root = screen.getRootPane();
        if (root != null) {
            root.revalidate();
            root.repaint();
            Window window = SwingUtilities.getWindowAncestor(root);
            if (window != null) {
                window.revalidate();
                window.repaint();
            }
        }
        screen.paintImmediately(0, 0, screen.getWidth(), screen.getHeight());
    }
}
