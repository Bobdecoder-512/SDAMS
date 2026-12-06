package sdams.gui.common;

import java.awt.Component;
import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Ready-made message dialogs, so every module asks and tells in the same way.
 *
 * Example: if (Dialogs.confirm(this, "Delete student", "Delete S-1042? This cannot be undone.", "Delete")) { ... }
 */
public final class Dialogs {

    private static final int MESSAGE_WIDTH = 360;

    private Dialogs() {
    }

    /** Asks a yes/no question. Returns true only if the person pressed the confirm button. */
    public static boolean confirm(Component parent, String title, String message, String confirmLabel) {
        return new FormDialog(owner(parent), title, body(message), confirmLabel).showDialog();
    }

    public static void info(Component parent, String title, String message) {
        FormDialog dialog = new FormDialog(owner(parent), title, body(message), "OK");
        dialog.hideCancel();
        dialog.showDialog();
    }

    public static void error(Component parent, String title, String message) {
        info(parent, title, message);
    }

    private static Window owner(Component component) {
        if (component == null) {
            return null;
        }
        if (component instanceof Window) {
            return (Window) component;
        }
        return SwingUtilities.getWindowAncestor(component);
    }

    private static JComponent body(String message) {
        JLabel label = new JLabel(Html.paragraph(message, MESSAGE_WIDTH));
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }
}
