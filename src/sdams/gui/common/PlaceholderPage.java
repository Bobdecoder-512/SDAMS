package sdams.gui.common;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The "not built yet" screen. Each placeholder module returns one of these for
 * every menu entry until the teammate replaces it with a real screen.
 */
public class PlaceholderPage extends BasePage {

    /**
     * @param screenName      what the screen will be, e.g. "Staff Report"
     * @param moduleClassName the class the teammate edits to replace it, e.g. "ManagerModule"
     */
    public PlaceholderPage(String screenName, String moduleClassName) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(left((JComponent) Box.createHorizontalStrut(420))); // fixes the card width; must be left-aligned like the rest
        box.add(left(new StatusBadge("Placeholder")));
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(left(label(screenName, Theme.FONT_PAGE_TITLE, Theme.TEXT)));
        box.add(Box.createVerticalStrut(Theme.SM));
        box.add(left(label(Html.paragraph(
                "This screen hasn't been built yet. It will appear here once the module that owns it is implemented.", 420),
                Theme.FONT_BODY, Theme.TEXT_MUTED)));
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(left(label("To replace it, edit " + moduleClassName + ".", Theme.FONT_CAPTION, Theme.TEXT_MUTED)));

        Card card = new Card(null, Theme.XL);
        card.setContent(box);

        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTH;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.insets = new Insets(Theme.XL, 0, 0, 0);
        holder.add(card, gc);
        setBody(holder);
    }

    private static JLabel label(String text, java.awt.Font font, java.awt.Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
