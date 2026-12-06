package sdams.gui.common;

import java.awt.BorderLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A label, an input and a line for the validation message directly under it.
 * The message line keeps its height when empty so the form does not jump.
 */
public class FormField extends JPanel {

    private final JLabel errorLabel = new JLabel(" ");
    private final JComponent input;

    public FormField(String labelText, JComponent input) {
        super(new BorderLayout(0, 6));
        this.input = input;
        setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_CAPTION_BOLD);
        label.setForeground(Theme.TEXT);

        errorLabel.setFont(Theme.FONT_CAPTION);
        errorLabel.setForeground(Theme.DANGER);

        add(label, BorderLayout.NORTH);
        add(input, BorderLayout.CENTER);
        add(errorLabel, BorderLayout.SOUTH);
    }

    public JComponent getInput() {
        return input;
    }

    /** Shows a message under the field and turns its border red. Null or empty clears it. */
    public void setError(String message) {
        boolean has = message != null && !message.isEmpty();
        errorLabel.setText(has ? message : " ");
        Inputs.setError(input, has);
    }

    public void clearError() {
        setError(null);
    }
}
