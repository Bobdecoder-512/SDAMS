package sdams.gui.admin;

import java.util.Arrays;
import java.util.List;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.gui.common.DashboardPage;
import sdams.gui.common.PlaceholderPage;

/**
 * Admin module: PLACEHOLDER.
 *
 * OWNER: the teammate responsible for the Admin role. The framework owner created
 * this file once and will not edit it again.
 *
 * TO BUILD YOUR MODULE
 *   1. Replace each placeholder entry below with an entry that builds one of YOUR
 *      screens, for example:
 *          new MenuEntry("book-classes", "Book Classes", () -> new BookClassesPage(navigator))
 *   2. Make every screen extend sdams.gui.common.BasePage, and take colours, fonts and
 *      spacing from sdams.gui.common.Theme (see docs/framework/README.md for the kit).
 *   3. Keep all your classes in this package (sdams.gui.admin). Session.getUser() tells you
 *      who is logged in; the Instructor module (sdams.gui.instructor) is a complete example.
 *
 * The labels below are provisional (from the early design notes): confirm them against
 * the assignment brief. The first entry is the screen shown right after login. Entry
 * ids must be unique within this module.
 */
public class AdminModule implements RoleModule {

    private static final String NAME = "AdminModule";

    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        return Arrays.asList(
                new MenuEntry("dashboard", "Dashboard", () -> DashboardPage.placeholder(NAME)),
                new MenuEntry("manage-staff", "Manage Staff", () -> new PlaceholderPage("Manage Staff", NAME)),
                new MenuEntry("manage-students", "Manage Students", () -> new PlaceholderPage("Manage Students", NAME)),
                new MenuEntry("payment-records", "Payment Records", () -> new PlaceholderPage("Payment Records", NAME)));
    }
}
