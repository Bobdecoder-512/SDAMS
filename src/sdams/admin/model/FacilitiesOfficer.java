package sdams.admin.model;

public class FacilitiesOfficer extends Staff {

    private String shift;

    public FacilitiesOfficer(String id, String name, String password, String contact, String gender,
                             String dateHired, String shift) {
        super(id, name, password, contact, gender, dateHired);
        this.shift = shift;
    }

    /** Used when reading one line of staff.txt. */
    public FacilitiesOfficer(String[] f) {
        this(f[0], f[1], f[2], f[4], f[5], f[7], f[6]);
    }

    @Override
    public String getRole() { return "Facilities Officer"; }

    @Override
    public String getShift() { return shift; }
}