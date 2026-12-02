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
        if (root == null) return;
        root.revalidate();
        root.repaint();
        Window window = SwingUtilities.getWindowAncestor(root);
        if (window != null) {
            window.revalidate();
            window.repaint();
        }
        // Flush the current hierarchy after the click and its focus and rollover events finish.
        SwingUtilities.invokeLater(() -> {
            if (screen.isShowing() && screen.getRootPane() == root) {
                root.paintImmediately(0, 0, root.getWidth(), root.getHeight());
            }
        });
    }
}
