package sdams.gui.login;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import sdams.gui.common.BrandMark;
import sdams.gui.common.FormField;
import sdams.gui.common.Html;
import sdams.gui.common.Inputs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.Theme;
import sdams.model.User;
import sdams.service.AuthService;

/**
 * The first screen: a charcoal brand panel beside a white sign-in form.
 *
 * The person never chooses a role. They type their staff or student ID and password;
 * AuthService finds the account in staff.txt or student.txt, and the screen reports
 * the logged-in user (who knows their own role) to whoever created it (the main window).
 */
public final class LoginScreen extends JPanel {

    private static final int FORM_WIDTH = 380;

    private final AuthService authService;
    private final Consumer<User> onSuccess;

    private final JTextField idInput = Inputs.textField(20);
    private final JPasswordField passwordInput = Inputs.passwordField(20);
    private final FormField idField = new FormField("Staff or student ID", idInput);
    private final FormField passwordField = new FormField("Password", passwordInput);
    private final JLabel generalError = new JLabel(" ");
    private final StyledButton signInButton = StyledButton.primary("Sign in");

    public LoginScreen(AuthService authService, Consumer<User> onSuccess) {
        super(new GridBagLayout());
        this.authService = authService;
        this.onSuccess = onSuccess;
        setBackground(Theme.WHITE);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridx = 0;
        gc.weightx = 0.45;
        add(buildBrandPanel(), gc);
        gc.gridx = 1;
        gc.weightx = 0.55;
        add(buildFormPanel(), gc);

        Inputs.setPlaceholder(idInput, "For example I004 or S001");
        idInput.addActionListener(e -> passwordInput.requestFocusInWindow());
        passwordInput.addActionListener(e -> submit());
        signInButton.addActionListener(e -> submit());
    }

    /** Clears the form and any messages (called after logout). */
    public void reset() {
        idInput.setText("");
        passwordInput.setText("");
        idField.clearError();
        passwordField.clearError();
        setGeneralError(null);
    }

    public void focusId() {
        SwingUtilities.invokeLater(() -> idInput.requestFocusInWindow());
    }

    private void submit() {
        idField.clearError();
        passwordField.clearError();
        setGeneralError(null);

        String id = idInput.getText().trim();
        String password = new String(passwordInput.getPassword());
        boolean complete = true;
        if (id.isEmpty()) {
            idField.setError("Enter your staff or student ID.");
            complete = false;
        }
        if (password.isEmpty()) {
            passwordField.setError("Enter your password.");
            complete = false;
        }
        if (!complete) {
            (id.isEmpty() ? idInput : passwordInput).requestFocusInWindow();
            return;
        }

        try {
            Optional<User> user = authService.authenticate(id, password);
            if (user.isPresent()) {
                passwordInput.setText("");
                onSuccess.accept(user.get());
                return;
            }
            // One message for both "no such ID" and "wrong password" on purpose.
            setGeneralError(authService.hasAnyAccount()
                    ? "Incorrect ID or password."
                    : "No accounts found. Run SDAMS from the project folder.");
            passwordInput.setText("");
            passwordInput.requestFocusInWindow();
        } catch (RuntimeException ex) { // for example UncheckedIOException from the repositories
            ex.printStackTrace();
            setGeneralError("Couldn't read the data files. Check the data folder.");
        }
    }

    private void setGeneralError(String message) {
        generalError.setText(message == null ? " " : Html.paragraph(message, FORM_WIDTH));
    }

    private JComponent buildBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.CHARCOAL);
        panel.setBorder(BorderFactory.createEmptyBorder(48, 56, 48, 56));
        panel.setPreferredSize(new Dimension(450, 600));

        JLabel name = new JLabel("SDAMS");
        name.setFont(Theme.font(Font.BOLD, 20));
        name.setForeground(Color.WHITE);
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.add(new BrandMark(40));
        top.add(Box.createHorizontalStrut(12));
        top.add(name);
        top.add(Box.createHorizontalGlue());
        panel.add(top, BorderLayout.NORTH);

        JLabel title = new JLabel("Self Defence Academy");
        title.setFont(Theme.FONT_DISPLAY);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Management System");
        subtitle.setFont(Theme.font(Font.PLAIN, 34));
        subtitle.setForeground(Theme.SIDEBAR_TEXT);
        JPanel bar = new JPanel();
        bar.setBackground(Theme.CRIMSON);
        bar.setPreferredSize(new Dimension(48, 4));
        bar.setMaximumSize(new Dimension(48, 4));
        JLabel description = new JLabel(Html.paragraph(
                "Classes, members, attendance and facilities, managed in one place.", 360));
        description.setFont(Theme.FONT_BODY);
        description.setForeground(Theme.SIDEBAR_TEXT);

        JPanel headline = new JPanel();
        headline.setOpaque(false);
        headline.setLayout(new BoxLayout(headline, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {title, subtitle, bar, description}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        headline.add(title);
        headline.add(subtitle);
        headline.add(Box.createVerticalStrut(Theme.LG));
        headline.add(bar);
        headline.add(Box.createVerticalStrut(Theme.LG));
        headline.add(description);

        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        gc.weightx = 1;
        centre.add(headline, gc);
        panel.add(centre, BorderLayout.CENTER);
        return panel;
    }

    private JComponent buildFormPanel() {
        JLabel title = new JLabel("Sign in");
        title.setFont(Theme.FONT_PAGE_TITLE);
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Use the account issued by your academy.");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_MUTED);
        generalError.setFont(Theme.FONT_CAPTION);
        generalError.setForeground(Theme.DANGER);
        generalError.setVerticalAlignment(JLabel.TOP);
        generalError.setPreferredSize(new Dimension(FORM_WIDTH, 18));

        JPanel block = new JPanel(new GridBagLayout());
        block.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.LINE_START;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, Theme.XS, 0);
        block.add(title, gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, Theme.LG, 0);
        block.add(subtitle, gc);
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, Theme.MD, 0);
        block.add(idField, gc);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, Theme.XS, 0);
        block.add(passwordField, gc);
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, Theme.SM, 0);
        block.add(generalError, gc);
        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 0, 0);
        block.add(signInButton, gc);
        block.setPreferredSize(new Dimension(FORM_WIDTH, block.getPreferredSize().height));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WHITE);
        panel.setPreferredSize(new Dimension(550, 600));
        panel.add(block);
        return panel;
    }
}
