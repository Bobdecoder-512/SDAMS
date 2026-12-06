package sdams.model.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Who a person is when they log in. For staff it is the Role column of
 * staff.txt; {@link #STUDENT} is for people who log in through student.txt.
 * The role decides which menu and screens open after login.
 *
 * <p>{@code STUDENT} never appears in staff.txt. When you need only the staff
 * roles (for example a drop-down in the Admin module) use {@link #staffRoles()}.
 *
 * @author Su Simin (TP095292) - shared enum, proposed for the common framework
 */
public enum Role implements FileValue {
    ADMIN("Admin", "Admin"),
    INSTRUCTOR("Instructor", "Instructor"),
    FACILITIES_OFFICER("Facilities Officer", "Facilities Officer"),
    ATTENDANCE_OFFICER("Attendance Officer", "Attendance Officer"),
    MANAGER("Manager", "Manager"),
    STUDENT("Student", "Student");

    private final String fileValue;
    private final String displayName;

    Role(String fileValue, String displayName) {
        this.fileValue = fileValue;
        this.displayName = displayName;
    }

    @Override
    public String getFileValue() {
        return fileValue;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    /** @return every role that can appear in staff.txt (all except STUDENT) */
    public static List<Role> staffRoles() {
        return Arrays.stream(values()).filter(role -> role != STUDENT).collect(Collectors.toList());
    }

    /**
     * Returns the display name so that combo boxes and tables show readable text.
     */
    @Override
    public String toString() {
        return displayName;
    }
}
