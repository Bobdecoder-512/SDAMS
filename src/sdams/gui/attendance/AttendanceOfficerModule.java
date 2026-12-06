package sdams.gui.attendance;

import java.util.Arrays;
import java.util.List;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.gui.common.DashboardPage;
import sdams.gui.common.PlaceholderPage;

/**
 * Attendance Officer module: PLACEHOLDER.
 *
 * OWNER: the teammate responsible for the Attendance Officer role. The framework owner created
 * this file once and will not edit it again.
 *
 * TO BUILD YOUR MODULE
 *   1. Replace each placeholder entry below with an entry that builds one of YOUR
 *      screens, for example:
 *          new MenuEntry("book-classes", "Book Classes", () -> new BookClassesPage(navigator))
 *   2. Make every screen extend sdams.gui.common.BasePage, and take colours, fonts and
 *      spacing from sdams.gui.common.Theme (see docs/framework/README.md for the kit).
 *   3. Keep all your classes in this package (sdams.gui.attendance). Session.getUser() tells you
 *      who is logged in; the Instructor module (sdams.gui.instructor) is a complete example.
 *
 * The labels below are provisional (from the early design notes): confirm them against
 * the assignment brief. The first entry is the screen shown right after login. Entry
 * ids must be unique within this module.
 */
public class AttendanceOfficerModule implements RoleModule {

    private static final String NAME = "AttendanceOfficerModule";

    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        return Arrays.asList(
                new MenuEntry("dashboard", "Dashboard", () -> DashboardPage.placeholder(NAME)),
                new MenuEntry("manage-attendance", "Manage Attendance", () -> new PlaceholderPage("Manage Attendance", NAME)),
                new MenuEntry("attendance-records", "Attendance Records", () -> new PlaceholderPage("Attendance Records", NAME)),
                new MenuEntry("reports", "Reports", () -> new PlaceholderPage("Reports", NAME)));
    }
}
