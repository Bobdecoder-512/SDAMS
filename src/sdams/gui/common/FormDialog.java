package sdams.gui.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.LayoutFocusTraversalPolicy;

/**
 * A modal dialog with a heading, your content and Cancel / primary buttons.
 * Use it for add and edit forms, so records are edited in a dialog rather than on
 * a separate page.
 *
 * The primary button calls your submit handler. Return true when the data was
 * valid and saved (the dialog closes), or false to keep it open and show errors.
 */
public class FormDialog extends JDialog {

    private static final int MIN_WIDTH = 440;

    private final StyledButton primaryButton;
    private final StyledButton cancelButton = StyledButton.secondary("Cancel");
    private BooleanSupplier submitHandler = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            return true;
        }
    };
    private boolean submitted;

    public FormDialog(Window owner, String title, JComponent body, String primaryLabel) {
        super(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        primaryButton = StyledButton.primary(primaryLabel);

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.FONT_CARD_TITLE);
        heading.setForeground(Theme.TEXT);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SM, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(Theme.SM, 0, 0, 0));
        footer.add(cancelButton);
        footer.add(primaryButton);

        JPanel root = new JPanel(new BorderLayout(0, Theme.MD));
        root.setBackground(Theme.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(Theme.LG, Theme.LG, Theme.MD, Theme.LG));
        root.add(heading, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        primaryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (submitHandler.getAsBoolean()) {
                    submitted = true;
                    dispose();
                }
            }
        });
        getRootPane().setDefaultButton(primaryButton);
        getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Start on the first input; if the body has none (a plain message), start on the
        // primary button, so the focus ring matches what the Enter key will do.
        setFocusTraversalPolicy(new LayoutFocusTraversalPolicy() {
            @Override
            public Component getDefaultComponent(Container root) {
                Component first = super.getDefaultComponent(root);
                return first == cancelButton ? primaryButton : first;
            }
        });

        setResizable(false);
        pack();
        if (getWidth() < MIN_WIDTH) {
            setSize(MIN_WIDTH, getHeight());
        }
        setLocationRelativeTo(owner);
    }

    /** What happens when the primary button is pressed. Return true to close the dialog. */
    public void setSubmitHandler(BooleanSupplier handler) {
        this.submitHandler = handler;
    }

    /** For message dialogs that only need one button. */
    public void hideCancel() {
        cancelButton.setVisible(false);
    }

    /** Shows the dialog and waits. Returns true if it was submitted, false if cancelled or closed. */
    public boolean showDialog() {
        submitted = false;
        setVisible(true);
        return submitted;
    }
}
