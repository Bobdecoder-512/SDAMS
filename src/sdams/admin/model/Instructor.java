package sdams.admin.model;

public class Instructor extends Staff {

    private String specialization;
    private int yearsOfExperience;

    /** Used when the admin creates or updates an instructor in the form. */
    public Instructor(String id, String name, String password, String contact, String gender,
                      String dateHired, String specialization, int yearsOfExperience) {
        super(id, name, password, contact, gender, dateHired);
        this.specialization = specialization;
        this.yearsOfExperience = yearsOfExperience;
    }

    /** Used when reading one line of staff.txt (constructor overloading). */
    public Instructor(String[] f) {
        this(f[0], f[1], f[2], f[4], f[5], f[7], f[8], toNumber(f[9]));
    }

    @Override
    public String getRole() { return "Instructor"; }

    @Override
    public String getSpecialization() { return specialization; }

    @Override
    public String getExperience() { return String.valueOf(yearsOfExperience); }

    private static int toNumber(String text) {
        try {
            return Integer.parseInt(text);
        } 
        catch (NumberFormatException error) {
            return 0;
        }
    }
}