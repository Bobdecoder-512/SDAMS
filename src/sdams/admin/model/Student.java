package sdams.admin.model;

/** One line in student.txt: id|name|password|contact|enrollmentDate|emergencyContact|dateOfBirth|gender */
public class Student extends User {

    private String enrollmentDate;
    private String emergencyContact;
    private String dateOfBirth;

    /** Used when the admin creates or updates a student in the form. */
    public Student(String id, String name, String password, String contact, String gender,
                   String dateOfBirth, String enrollmentDate, String emergencyContact) {
        super(id, name, password, contact, gender);
        this.dateOfBirth = dateOfBirth;
        this.enrollmentDate = enrollmentDate;
        this.emergencyContact = emergencyContact;
    }

    /** Used when reading one line of student.txt (constructor overloading). */
    public Student(String[] f) {
        this(f[0], f[1], f[2], f[3], f[7], f[6], f[4], f[5]);
    }

    public String getEnrollmentDate() { return enrollmentDate; }

    public String getEmergencyContact() { return emergencyContact; }

    public String getDateOfBirth() { return dateOfBirth; }

    @Override
    public String toFileLine() {
        return getId() + "|" + getName() + "|" + getPassword() + "|" + getContact() + "|"
                + enrollmentDate + "|" + emergencyContact + "|" + dateOfBirth + "|" + getGender();
    }
}