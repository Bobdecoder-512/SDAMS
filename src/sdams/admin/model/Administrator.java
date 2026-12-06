package sdams.admin.model;

/**
 * Admin accounts are managed by the Manager, not by the Admin module.
 * They still have to be read from staff.txt, so they are written back when the file is saved.
 */
public class Administrator extends Staff {

    public Administrator(String[] f) {
        super(f[0], f[1], f[2], f[4], f[5], f[7]);
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public boolean canBeManagedByAdmin() { return false; }
}