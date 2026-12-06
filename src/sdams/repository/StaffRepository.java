package sdams.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import sdams.model.Instructor;
import sdams.model.PlaceholderStaff;
import sdams.model.Staff;
import sdams.model.enums.Discipline;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Repository for staff.txt. It builds an {@link Instructor} for instructors and
 * a {@link PlaceholderStaff} for every other role, so everyone in the file can
 * log in. When another module adds its own {@link Staff} subclass, add one case
 * to {@link #parseLine(String[])}.
 *
 * <p>Read-only for now: writing staff is the Admin module's job.
 *
 * @author Su Simin (TP095292) - placeholder for the shared framework, extended at integration
 */
public class StaffRepository extends FileRepository<Staff> {

    /** Column names written on the first line of staff.txt. */
    public static final String HEADER =
            "StaffID|Name|Password|Role|ContactNumber|Gender|Shift|DateHired|Specialization|YearofExperience";

    public StaffRepository() {
        super(Constants.STAFF_FILE, "", HEADER);
    }

    /**
     * @throws UnsupportedOperationException always, until the Admin module takes over writing staff
     */
    @Override
    public void saveAll(List<Staff> items) {
        throw new UnsupportedOperationException("staff.txt is read-only until the Admin module writes staff.");
    }

    /**
     * @param instructorId a staff ID
     * @return the instructor with that ID, or empty
     */
    public Optional<Instructor> findInstructor(String instructorId) {
        return findById(instructorId).filter(Instructor.class::isInstance).map(Instructor.class::cast);
    }

    @Override
    protected Staff parseLine(String[] f) {
        DataFormat.requireFields(f, 10);
        Role role = DataFormat.parseEnum(Role.class, f[3]);
        Gender gender = DataFormat.parseEnum(Gender.class, f[5]);
        LocalDate dateHired = DateUtil.parseDate(f[7]);
        switch (role) {
            case INSTRUCTOR:
                return new Instructor(f[0], f[1], f[2], f[4], gender, dateHired,
                        DataFormat.parseEnum(Discipline.class, f[8]), Integer.parseInt(f[9]));
            case STUDENT:
                throw new IllegalArgumentException("Student is not a staff role");
            default:
                return new PlaceholderStaff(f[0], f[1], f[2], role, f[4], gender, DataFormat.nullable(f[6]), dateHired);
        }
    }
}
