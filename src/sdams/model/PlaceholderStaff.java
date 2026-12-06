package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;

/**
 * A staff member whose role module has not been built yet (Manager, Admin,
 * Facilities Officer, Attendance Officer). It lets these people log in and see
 * their module's placeholder screens.
 *
 * <p>When a module owner writes the real subclass of {@link Staff} (as the
 * Instructor module did), {@code StaffRepository.parseLine} should build that
 * class for the role instead of this one.
 *
 * @author SDAMS framework (integration)
 */
public class PlaceholderStaff extends Staff {

    public PlaceholderStaff(String id, String name, String password, Role role, String contactNumber,
            Gender gender, String shift, LocalDate dateHired) {
        super(id, name, password, role, contactNumber, gender, shift, dateHired);
    }
}
