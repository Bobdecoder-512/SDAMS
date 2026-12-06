package sdams.gui.common;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A small summary card: caption, big value and an optional hint line.
 * It only displays text; the module decides what the numbers are.
 */
public class StatCard extends Card {

    private final JLabel captionLabel;
    private final JLabel valueLabel;
    private final JLabel hintLabel;

    public StatCard(String caption, String value) {
        super(null, Theme.MD);
        captionLabel = label(caption, Theme.FONT_CAPTION, Theme.TEXT_MUTED);
        valueLabel = label(value, Theme.FONT_PAGE_TITLE, Theme.TEXT);
        hintLabel = label("", Theme.FONT_CAPTION, Theme.TEXT_MUTED);
        hintLabel.setVisible(false);

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(captionLabel);
        box.add(javax.swing.Box.createVerticalStrut(Theme.XS));
        box.add(valueLabel);
        box.add(javax.swing.Box.createVerticalStrut(Theme.XS));
        box.add(hintLabel);
        setContent(box);
    }

    public void setCaption(String caption) {
        captionLabel.setText(caption);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /** Small muted line under the value, e.g. "+4 this week". Empty text hides it. */
    public void setHint(String hint) {
        boolean has = hint != null && !hint.isEmpty();
        hintLabel.setText(has ? hint : "");
        hintLabel.setVisible(has);
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }
}
