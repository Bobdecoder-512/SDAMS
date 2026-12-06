package sdams.admin.model;

/** Same idea as Administrator: kept in staff.txt, but the Admin module can't change it. */
public class Manager extends Staff {

    public Manager(String[] f) {
        super(f[0], f[1], f[2], f[4], f[5], f[7]);
    }

    @Override
    public String getRole() { return "Manager"; }

    @Override
    public boolean canBeManagedByAdmin() { return false; }
}