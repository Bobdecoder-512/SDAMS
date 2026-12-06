package sdams.gui.common;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * The strip above a table: controls on the left (search box, filters) and the main
 * action on the right (for example "+ Add student"). Gaps are handled for you, so
 * every screen's toolbar lines up the same way.
 *
 * Usage: setToolbar(new Toolbar().addLeft(searchField).addLeft(filterButton).addRight(addButton));
 */
public class Toolbar extends JPanel {

    private final JPanel left = group();
    private final JPanel right = group();

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(false);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.EAST);
    }

    /** Adds a control to the left group, after the ones already there. */
    public Toolbar addLeft(JComponent component) {
        append(left, component);
        return this;
    }

    /** Adds a control to the right group, after the ones already there. */
    public Toolbar addRight(JComponent component) {
        append(right, component);
        return this;
    }

    private static JPanel group() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        return panel;
    }

    private static void append(JPanel group, JComponent component) {
        if (group.getComponentCount() > 0) {
            group.add(Box.createHorizontalStrut(Theme.SM));
        }
        component.setAlignmentY(Component.CENTER_ALIGNMENT);
        group.add(component);
        group.revalidate();
    }
}
