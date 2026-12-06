package sdams.admin.model;

/**
 * Parent class of every staff role. One line in staff.txt looks like:
 * id|name|password|role|contact|gender|shift|dateHired|specialization|yearsOfExperience
 */
public abstract class Staff extends User {

    private String dateHired;

    public Staff(String id, String name, String password, String contact, String gender, String dateHired) {
        super(id, name, password, contact, gender);
        this.dateHired = dateHired;
    }

    public String getDateHired() { return dateHired; }

    /** Role text saved in the file, e.g. "Instructor". Every subclass must give its own. */
    public abstract String getRole();

    // Fields that only some roles have. Roles without them keep "null", as in the file format.
    // Subclasses that do have them override these methods.
    public String getShift() { return "null"; }

    public String getSpecialization() { return "null"; }

    public String getExperience() { return "null"; }

    /** Admin may manage instructors, facilities officers and attendance officers. */
    public boolean canBeManagedByAdmin() { return true; }

    @Override
    public String toFileLine() {
        return getId() + "|" + getName() + "|" + getPassword() + "|" + getRole() + "|" + getContact() + "|"
                + getGender() + "|" + getShift() + "|" + dateHired + "|" + getSpecialization() + "|" + getExperience();
    }
}