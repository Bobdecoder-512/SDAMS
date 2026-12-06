package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student module's class (one line of student.txt), used
 * here only to show class rosters. Replace it with the Student module's real
 * class at integration; the Instructor module only calls getId(), getName(),
 * getContactNumber() and getEmergencyContact().
 * <p>
 * File format:
 * {@code StudentID|Name|Password|ContactNumber|EnrollmentDate|EmergencyContact|DOB|Gender}
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class Student extends User {

    private final LocalDate enrollmentDate;
    private final String emergencyContact;
    private final LocalDate dateOfBirth;

    public Student(String id, String name, String password, String contactNumber, LocalDate enrollmentDate,
            String emergencyContact, LocalDate dateOfBirth, Gender gender) {
        super(id, name, password, contactNumber, gender);
        this.enrollmentDate = enrollmentDate;
        this.emergencyContact = emergencyContact;
        this.dateOfBirth = dateOfBirth;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(getId(), getName(), getPassword(), getContactNumber(),
                DateUtil.format(enrollmentDate), emergencyContact, DateUtil.format(dateOfBirth), getGender());
    }

    /**
     * Students log in through student.txt and always have the Student role. The
     * Student module keeps this method when it replaces this placeholder class.
     */
    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}
