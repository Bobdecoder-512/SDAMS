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
 * Shown instead of a screen that failed to build or to refresh. A bug in one
 * teammate's screen therefore never crashes the shell or anyone else's work.
 */
public class ErrorPage extends BasePage {

    private static final int MAX_DETAIL = 240;

    public ErrorPage(String screenName, Throwable cause) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(left((JComponent) Box.createHorizontalStrut(420))); // fixes the card width; must be left-aligned like the rest
        box.add(left(new StatusBadge("Error", Theme.RED_BG, Theme.RED_FG)));
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(left(label("This screen couldn't be opened", Theme.FONT_PAGE_TITLE, Theme.TEXT)));
        box.add(Box.createVerticalStrut(Theme.SM));
        box.add(left(label(Html.paragraph(
                screenName + " failed to load. The rest of the application still works.", 420),
                Theme.FONT_BODY, Theme.TEXT_MUTED)));
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(left(label(Html.paragraph(describe(cause), 420), Theme.FONT_MONO, Theme.RED_FG)));
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(left(label("Tell the person who owns this module. The full stack trace is in the console.",
                Theme.FONT_CAPTION, Theme.TEXT_MUTED)));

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

    private static String describe(Throwable cause) {
        if (cause == null) {
            return "Unknown error";
        }
        String text = cause.getClass().getSimpleName();
        if (cause.getMessage() != null) {
            text += ": " + cause.getMessage();
        }
        return text.length() > MAX_DETAIL ? text.substring(0, MAX_DETAIL) + "..." : text;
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
