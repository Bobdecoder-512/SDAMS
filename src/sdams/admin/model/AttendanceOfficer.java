package sdams.admin.model;

public class AttendanceOfficer extends Staff {

    private String shift;

    public AttendanceOfficer(String id, String name, String password, String contact, String gender,
                             String dateHired, String shift) {
        super(id, name, password, contact, gender, dateHired);
        this.shift = shift;
    }

    /** Used when reading one line of staff.txt. */
    public AttendanceOfficer(String[] f) {
        this(f[0], f[1], f[2], f[4], f[5], f[7], f[6]);
    }

    @Override
    public String getRole() { return "Attendance Officer"; }

    @Override
    public String getShift() { return shift; }
}