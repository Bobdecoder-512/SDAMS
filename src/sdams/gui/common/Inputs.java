package sdams.gui.common;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;

/**
 * Factory for styled text inputs. Use them on a white surface (a Card or a dialog),
 * which is where forms live.
 */
public final class Inputs {

    static final String ERROR_KEY = "sdams.fieldError";
    static final String PLACEHOLDER_KEY = "sdams.placeholder";

    private Inputs() {
    }

    public static JTextField textField(int columns) {
        return style(new JTextField(columns));
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = style(new JPasswordField(columns));
        field.setEchoChar('\u2022');
        return field;
    }

    /** Applies the SDAMS look to any text component (text field, text area, ...). */
    public static <T extends JTextComponent> T style(final T field) {
        field.setFont(Theme.FONT_BODY);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.WHITE);
        field.setCaretColor(Theme.TEXT);
        field.setSelectionColor(new Color(0xF3C9C9));
        field.setSelectedTextColor(Theme.TEXT);
        field.setBorder(new FieldBorder());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
        return field;
    }

    /** Grey hint shown while the field is empty, for example "Search by ID or name". */
    public static void setPlaceholder(JTextComponent field, String hint) {
        field.putClientProperty(PLACEHOLDER_KEY, hint);
        field.repaint();
    }

    /** Marks an input as invalid (red border) or valid again. FormField does this for you. */
    public static void setError(JComponent field, boolean error) {
        field.putClientProperty(ERROR_KEY, Boolean.valueOf(error));
        field.repaint();
    }
}
