package sdams.gui.shell;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.model.User;
import sdams.gui.common.ErrorPage;
import sdams.gui.common.Theme;

/**
 * The shared dashboard framework: sidebar on the left, top bar and content area
 * on the right. It is the same for all six roles; only the menu entries differ.
 *
 * open() loads a module's entries into the sidebar and shows the first one.
 * close() forgets everything, so the next person to log in starts clean.
 */
public final class ApplicationShell extends JPanel implements Navigator {

    private final Sidebar sidebar;
    private final TopBar topBar = new TopBar();
    private final ContentArea content = new ContentArea();
    private List<MenuEntry> entries = Collections.emptyList();

    public ApplicationShell(Runnable onLogout) {
        super(new BorderLayout());
        sidebar = new Sidebar(this::navigateTo, onLogout);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.PAGE_GRAY);
        main.add(topBar, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
    }

    /** Shows the workspace of a freshly logged-in user. */
    public void open(User user, RoleModule module) {
        close();
        entries = loadEntries(module);
        sidebar.setUser(user);
        sidebar.setEntries(entries);
        topBar.setUser(user);
        navigateTo(entries.get(0).getId());
        parkFocus();
    }

    /**
     * After login the keyboard focus would otherwise land on the first sidebar item and
     * draw a focus ring on it. Park it on the content area instead (unless the screen
     * already put it on one of its own inputs). Tab still reaches the menu.
     */
    private void parkFocus() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (owner == null || !SwingUtilities.isDescendingFrom(owner, content)) {
                    content.requestFocusInWindow();
                }
            }
        });
    }

    /** Clears the sidebar and every cached screen. */
    public void close() {
        content.clear();
        sidebar.setEntries(Collections.<MenuEntry>emptyList());
        topBar.setTitle(null);
        entries = Collections.emptyList();
    }

    @Override
    public void navigateTo(String entryId) {
        for (MenuEntry entry : entries) {
            if (entry.getId().equals(entryId)) {
                sidebar.setActive(entryId);
                topBar.setTitle(entry.getLabel());
                content.show(entry);
                return;
            }
        }
        System.err.println("SDAMS: no menu entry with id '" + entryId + "' in the current module");
    }

    /** Asks the module for its entries; a faulty module yields one error screen instead of a crash. */
    private List<MenuEntry> loadEntries(RoleModule module) {
        try {
            List<MenuEntry> list = module.getMenuEntries(this);
            if (list == null || list.isEmpty()) {
                throw new IllegalStateException("The module returned no menu entries");
            }
            Set<String> ids = new HashSet<String>();
            for (MenuEntry entry : list) {
                if (!ids.add(entry.getId())) {
                    throw new IllegalStateException("Two menu entries share the id '" + entry.getId() + "'");
                }
            }
            return new ArrayList<MenuEntry>(list);
        } catch (RuntimeException | LinkageError ex) {
            ex.printStackTrace();
            final Throwable cause = ex;
            return Collections.singletonList(
                    new MenuEntry("module-error", "Module error", () -> new ErrorPage("This module", cause)));
        }
    }
}
