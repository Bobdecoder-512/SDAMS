package sdams;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import sdams.gui.common.Theme;
import sdams.gui.shell.MainWindow;
import sdams.repository.StaffRepository;
import sdams.repository.StudentRepository;
import sdams.service.AuthService;

/**
 * Starts SDAMS. Run it from the project folder, because the data files are read from
 * the {@code data} folder next to {@code src}.
 *
 * <p>This is the only place that wires the application together: the login service,
 * the module registry and the window.
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts SDAMS on the Swing event thread.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Smooth text must be requested before the first Swing component exists.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                AuthService authService = new AuthService(new StaffRepository(), new StudentRepository());
                new MainWindow(authService, new ModuleRegistry()::createFor).setVisible(true);
            } catch (RuntimeException e) { // for example the data folder cannot be created
                JOptionPane.showMessageDialog(null, "SDAMS could not start.\n" + e.getMessage(),
                        "SDAMS", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
