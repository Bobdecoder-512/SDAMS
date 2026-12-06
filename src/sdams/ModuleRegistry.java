package sdams;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import sdams.core.RoleModule;
import sdams.gui.admin.AdminModule;
import sdams.gui.attendance.AttendanceOfficerModule;
import sdams.gui.facilities.FacilitiesOfficerModule;
import sdams.gui.instructor.InstructorModule;
import sdams.gui.manager.ManagerModule;
import sdams.gui.student.StudentModule;
import sdams.model.enums.Role;

/**
 * The ONLY class that names the six role modules.
 *
 * All six are registered here once, so nobody has to edit this file when they build
 * their module: they fill in their own XxxModule class instead. A module is created
 * only when someone with that role logs in (and the session already holds that user).
 */
public final class ModuleRegistry {

    private final Map<Role, Supplier<? extends RoleModule>> factories =
            new EnumMap<Role, Supplier<? extends RoleModule>>(Role.class);

    public ModuleRegistry() {
        factories.put(Role.MANAGER, ManagerModule::new);
        factories.put(Role.ADMIN, AdminModule::new);
        factories.put(Role.INSTRUCTOR, InstructorModule::new);
        factories.put(Role.STUDENT, StudentModule::new);
        factories.put(Role.FACILITIES_OFFICER, FacilitiesOfficerModule::new);
        factories.put(Role.ATTENDANCE_OFFICER, AttendanceOfficerModule::new);
    }

    /** Creates a fresh module for the role. */
    public RoleModule createFor(Role role) {
        Supplier<? extends RoleModule> factory = factories.get(role);
        if (factory == null) {
            throw new IllegalStateException("No module is registered for role " + role);
        }
        return factory.get();
    }
}
