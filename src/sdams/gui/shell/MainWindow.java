package sdams.gui.shell;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.function.Function;
import javax.swing.JFrame;
import javax.swing.JPanel;
import sdams.core.RoleModule;
import sdams.core.Session;
import sdams.gui.common.BrandMark;
import sdams.gui.common.Dialogs;
import sdams.gui.login.LoginScreen;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.AuthService;
import sdams.util.Constants;

/**
 * The one and only window. It swaps between two states: the login screen and the
 * application shell. Logging out is therefore just a switch back to the login
 * state, and nothing from the previous user can survive it.
 *
 * It is handed a lookup (role to module) instead of knowing the modules itself.
 */
public final class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String CARD_LOGIN = "login";
    private static final String CARD_SHELL = "shell";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginScreen loginScreen;
    private final ApplicationShell shell;
    private final transient Function<Role, RoleModule> moduleLookup;

    public MainWindow(AuthService authService, Function<Role, RoleModule> moduleLookup) {
        super(Constants.APP_SHORT_NAME + " - " + Constants.APP_NAME);
        this.moduleLookup = moduleLookup;

        loginScreen = new LoginScreen(authService, this::onLogin);
        shell = new ApplicationShell(this::onLogout);
        root.add(loginScreen, CARD_LOGIN);
        root.add(shell, CARD_SHELL);
        setContentPane(root);
        setIconImage(BrandMark.createImage(64));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setMinimumSize(new Dimension(Math.min(1100, screen.width), Math.min(700, screen.height)));
        setSize(Math.min(1280, (int) (screen.width * 0.92)), Math.min(800, (int) (screen.height * 0.9)));
        setLocationRelativeTo(null);
        cards.show(root, CARD_LOGIN);
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible && !Session.isLoggedIn()) {
            loginScreen.focusId();
        }
    }

    private void onLogin(User user) {
        Session.start(user); // before the module exists: modules may read the session in their constructor
        try {
            RoleModule module = moduleLookup.apply(user.getRole());
            if (module == null) {
                throw new IllegalStateException("No module is registered for " + user.getRole());
            }
            shell.open(user, module);
        } catch (RuntimeException | LinkageError ex) {
            ex.printStackTrace();
            shell.close();
            Session.end();
            Dialogs.error(this, "Can't open your workspace",
                    "The " + user.getRole().getDisplayName() + " module failed to load.\n" + ex);
            return;
        }
        cards.show(root, CARD_SHELL);
    }

    private void onLogout() {
        shell.close();
        Session.end();
        loginScreen.reset();
        cards.show(root, CARD_LOGIN);
        loginScreen.focusId();
    }
}
