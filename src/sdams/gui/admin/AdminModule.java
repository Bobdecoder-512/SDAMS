package sdams.gui.admin;

import java.util.Arrays;
import java.util.List;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.repository.PaymentRepository;
import sdams.repository.StaffRepository;
import sdams.repository.StudentRepository;

/**
 * Admin module: Dashboard, Manage Staff, Manage Students and Payment Records.
 * The repositories are created once per login and shared by the screens.
 *
 * @author Sun Jizhou (TP087576)
 */
public class AdminModule implements RoleModule {

    public static final String DASHBOARD = "dashboard";
    public static final String MANAGE_STAFF = "manage-staff";
    public static final String MANAGE_STUDENTS = "manage-students";
    public static final String PAYMENT_RECORDS = "payment-records";

    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        StaffRepository staffRepo = new StaffRepository();
        StudentRepository studentRepo = new StudentRepository();
        PaymentRepository paymentRepo = new PaymentRepository();

        return Arrays.asList(
                new MenuEntry(DASHBOARD, "Dashboard",
                        () -> new AdminDashboardPage(staffRepo, studentRepo, paymentRepo, navigator)),
                new MenuEntry(MANAGE_STAFF, "Manage Staff", () -> new StaffPage(staffRepo)),
                new MenuEntry(MANAGE_STUDENTS, "Manage Students", () -> new StudentPage(studentRepo)),
                new MenuEntry(PAYMENT_RECORDS, "Payment Records",
                        () -> new PaymentRecordsPage(paymentRepo, studentRepo)));
    }
}
