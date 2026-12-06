package sdams.tools;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import sdams.ModuleRegistry;
import sdams.core.MenuEntry;
import sdams.core.RoleModule;
import sdams.core.Session;
import sdams.gui.common.BasePage;
import sdams.gui.common.Theme;
import sdams.model.Instructor;
import sdams.model.PlaceholderStaff;
import sdams.model.Staff;
import sdams.model.Student;
import sdams.model.User;
import sdams.model.enums.Discipline;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.repository.StaffRepository;
import sdams.repository.StudentRepository;

/**
 * A quick check to run before opening a pull request: for every role it logs in a user
 * (a real account from the data files, or a made-up one if the files have none), creates
 * the module, asks for the menu entries, builds every screen and calls onShow().
 * It prints PASS or FAIL per role and exits with code 1 if anything failed.
 *
 * Run from the project folder:  java -cp out sdams.tools.ModuleSmokeTest
 * It runs without a screen, so a screen that opens a dialog while being built fails here.
 */
public final class ModuleSmokeTest {

    private static final String PHONE = "01234567890";

    private ModuleSmokeTest() {
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        Theme.install();
        ModuleRegistry registry = new ModuleRegistry();
        List<Staff> staff = new StaffRepository().findAll();
        List<Student> students = new StudentRepository().findAll();
        int failures = 0;

        for (Role role : Role.values()) {
            User user = realUser(role, staff, students);
            String note = "";
            if (user == null) {
                user = madeUpUser(role);
                note = "  (no account in the data files, used a made-up user)";
            }
            String problem = check(registry, role, user);
            if (problem == null) {
                System.out.println("PASS  " + role.getDisplayName() + note);
            } else {
                System.out.println("FAIL  " + role.getDisplayName() + ": " + problem);
                failures++;
            }
        }
        System.out.println(failures == 0 ? "All modules OK." : failures + " module(s) failed.");
        System.exit(failures == 0 ? 0 : 1);
    }

    private static User realUser(Role role, List<Staff> staff, List<Student> students) {
        if (role == Role.STUDENT) {
            return students.isEmpty() ? null : students.get(0);
        }
        for (Staff member : staff) {
            if (member.getRole() == role) {
                return member;
            }
        }
        return null;
    }

    private static User madeUpUser(Role role) {
        LocalDate today = LocalDate.now();
        switch (role) {
            case STUDENT:
                return new Student("S999", "Test Student", "x", PHONE, today, PHONE, LocalDate.of(2000, 1, 1), Gender.MALE);
            case INSTRUCTOR:
                return new Instructor("I999", "Test Instructor", "x", PHONE, Gender.MALE, today, Discipline.values()[0], 1);
            default:
                return new PlaceholderStaff("X999", "Test " + role.getDisplayName(), "x", role, PHONE, Gender.MALE, null, today);
        }
    }

    private static String check(ModuleRegistry registry, Role role, User user) {
        Session.start(user);
        try {
            RoleModule module = registry.createFor(role);
            List<MenuEntry> entries = module.getMenuEntries(id -> { });
            if (entries == null || entries.isEmpty()) {
                return "no menu entries";
            }
            Set<String> ids = new HashSet<String>();
            for (MenuEntry entry : entries) {
                if (!ids.add(entry.getId())) {
                    return "duplicate entry id '" + entry.getId() + "'";
                }
                BasePage page = entry.createPage();
                if (page == null) {
                    return "entry '" + entry.getId() + "' built a null page";
                }
                page.onShow();
            }
            return null;
        } catch (RuntimeException | LinkageError ex) {
            return ex.toString();
        } finally {
            Session.end();
        }
    }
}
