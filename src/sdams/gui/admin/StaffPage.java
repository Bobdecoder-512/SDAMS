package sdams.gui.admin;

import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sdams.gui.common.Dialogs;
import sdams.gui.common.FormDialog;
import sdams.gui.common.FormField;
import sdams.gui.common.Inputs;
import sdams.gui.common.Theme;
import sdams.model.Instructor;
import sdams.model.PlaceholderStaff;
import sdams.model.Staff;
import sdams.model.enums.Discipline;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.repository.ClassSessionRepository;
import sdams.repository.FacilityProblemRepository;
import sdams.repository.RatingRepository;
import sdams.repository.StaffRepository;
import sdams.util.DateUtil;

/**
 * Manage Staff: add, view, search, edit and delete instructors, facilities officers
 * and attendance officers. Admin and manager accounts are not shown here.
 *
 * @author Sun Jizhou (TP087576)
 */
public class StaffPage extends RecordListPage {

    /** The roles the Admin may manage. The ID prefix comes from the role. */
    private static final Role[] ROLES = {Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER};
    private static final String[] SHIFTS = {"Morning", "Noon"};

    private final StaffRepository staffRepo;

    public StaffPage(StaffRepository staffRepo) {
        super(new String[]{"Staff ID", "Name", "Role", "Contact", "Gender", "Date Hired",
                "Shift", "Specialization", "Experience (yrs)"}, "Search by ID, name, role...", "+ Add staff");
        this.staffRepo = staffRepo;
    }

    @Override
    protected List<String[]> loadRows() {
        List<String[]> rows = new ArrayList<>();
        for (Staff s : staffRepo.findAll()) {
            if (!isManaged(s.getRole())) {
                continue;   // admin and manager accounts are not managed here
            }
            String specialization = "-";
            String experience = "-";
            if (s instanceof Instructor) {   // only instructors have these two fields
                Instructor instructor = (Instructor) s;
                specialization = instructor.getSpecialization().toString();
                experience = String.valueOf(instructor.getYearsOfExperience());
            }
            rows.add(new String[]{s.getId(), s.getName(), s.getRole().toString(), s.getContactNumber(),
                    s.getGender().toString(), DateUtil.format(s.getDateHired()), show(s.getShift()),
                    specialization, experience});
        }
        return rows;
    }

    @Override
    protected void openForm(String id) {
        Staff existing = id == null ? null : staffRepo.findById(id).orElse(null);

        JTextField name = Inputs.textField(22);
        JPasswordField password = Inputs.passwordField(22);
        JComboBox<Role> role = new JComboBox<>(ROLES);
        JTextField contact = Inputs.textField(22);
        JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        JTextField hired = Inputs.textField(22);
        hired.setText(AdminRules.today());
        JComboBox<String> shift = new JComboBox<>(SHIFTS);
        JComboBox<Discipline> specialization = new JComboBox<>(Discipline.values());
        JTextField years = Inputs.textField(22);
        years.setText("0");

        if (existing != null) {   // edit: show the current values
            name.setText(existing.getName());
            password.setText(existing.getPassword());
            role.setSelectedItem(existing.getRole());
            role.setEnabled(false);   // the role decides the ID prefix, so it can't be changed
            contact.setText(existing.getContactNumber());
            gender.setSelectedItem(existing.getGender());
            hired.setText(DateUtil.format(existing.getDateHired()));
            if (existing.getShift() != null) {
                shift.setSelectedItem(existing.getShift());
            }
            if (existing instanceof Instructor) {
                specialization.setSelectedItem(((Instructor) existing).getSpecialization());
                years.setText(String.valueOf(((Instructor) existing).getYearsOfExperience()));
            }
        }

        FormField nameField = new FormField("Name", name);
        FormField passwordField = new FormField("Password", password);
        FormField contactField = new FormField("Contact No.", contact);
        FormField hiredField = new FormField("Date Hired (dd/MM/yyyy)", hired);
        FormField yearsField = new FormField("Years of Experience", years);

        JPanel body = new JPanel(new GridLayout(0, 2, Theme.MD, Theme.SM));
        body.setOpaque(false);
        body.add(nameField);
        body.add(passwordField);
        body.add(new FormField("Role", role));
        body.add(contactField);
        body.add(new FormField("Gender", gender));
        body.add(hiredField);
        body.add(new FormField("Shift (officers)", shift));
        body.add(new FormField("Specialization (instructor)", specialization));
        body.add(yearsField);

        // Instructors have a specialization and experience; officers have a shift
        Runnable matchRole = () -> {
            boolean instructor = role.getSelectedItem() == Role.INSTRUCTOR;
            specialization.setEnabled(instructor);
            years.setEnabled(instructor);
            shift.setEnabled(!instructor);
        };
        role.addActionListener(e -> matchRole.run());
        matchRole.run();

        String title = existing == null ? "Add Staff" : "Edit Staff " + id;
        FormDialog dialog = new FormDialog(owner(), title, body, "Save");
        String[] savedId = new String[1];
        dialog.setSubmitHandler(() -> {
            // Check every field so all problems are shown at once
            boolean ok = AdminRules.apply(nameField, AdminRules.nameError(name.getText().trim()));
            ok &= AdminRules.apply(passwordField, AdminRules.passwordError(new String(password.getPassword())));
            ok &= AdminRules.apply(contactField, AdminRules.phoneError("Contact number", contact.getText().trim()));
            ok &= AdminRules.apply(hiredField, AdminRules.pastDateError("Date hired", hired.getText()));
            Role chosen = (Role) role.getSelectedItem();
            if (chosen == Role.INSTRUCTOR) {
                ok &= AdminRules.apply(yearsField, AdminRules.numberError("Years of experience", years.getText(), 0, 60));
            } else {
                yearsField.clearError();
            }
            if (!ok) {
                return false;   // keep the form open
            }

            String newId = existing == null ? nextId(chosen) : id;
            LocalDate hiredDate = AdminRules.parseDate(hired.getText());
            // Parent type, child object: whichever role is chosen, it is stored as a Staff
            Staff staff;
            if (chosen == Role.INSTRUCTOR) {
                staff = new Instructor(newId, name.getText().trim(), new String(password.getPassword()),
                        contact.getText().trim(), (Gender) gender.getSelectedItem(), hiredDate,
                        (Discipline) specialization.getSelectedItem(), Integer.parseInt(years.getText().trim()));
            } else {
                staff = new PlaceholderStaff(newId, name.getText().trim(), new String(password.getPassword()),
                        chosen, contact.getText().trim(), (Gender) gender.getSelectedItem(),
                        (String) shift.getSelectedItem(), hiredDate);
            }
            try {
                if (existing == null) {
                    staffRepo.add(staff);
                } else {
                    staffRepo.update(staff);
                }
            } catch (Exception ex) {
                Dialogs.error(this, "Could not save", ex.getMessage());
                return false;
            }
            savedId[0] = newId;
            return true;
        });
        if (dialog.showDialog()) {
            reload();
            Dialogs.info(this, "Saved", savedId[0] + " - " + name.getText().trim() + " has been saved.");
        }
    }

    @Override
    protected String findLinks(String id) {
        String result = "";
        if (id.startsWith("I")) {        // instructors are used by classes, ratings and problem reports
            result += AdminRules.usage(new ClassSessionRepository().findAll().stream()
                    .filter(c -> c.getInstructorId().equals(id)).count(), "class(es)");
            result += AdminRules.usage(new RatingRepository().findAll().stream()
                    .filter(r -> r.getInstructorId().equals(id)).count(), "rating(s)");
            result += AdminRules.usage(new FacilityProblemRepository().findAll().stream()
                    .filter(p -> id.equals(p.getReportedBy())).count(), "facility problem report(s)");
        } else if (id.startsWith("T")) { // attendance officers are used by attendance records
            result += AdminRules.usage(AdminRules.countAttendance(6, id), "attendance record(s)");
        }
        return result;                   // facilities officers are not linked to any other file
    }

    @Override
    protected void deleteRecord(String id) throws Exception {
        staffRepo.delete(id);
    }

    private static boolean isManaged(Role role) {
        for (Role managed : ROLES) {
            if (managed == role) {
                return true;
            }
        }
        return false;
    }

    /**
     * Next staff ID: the role's letter plus the highest number used by ANY staff member + 1
     * (the team numbers staff in one sequence: A001 ... I004 ... F014 ... T025).
     */
    private String nextId(Role role) {
        int highest = 0;
        for (Staff s : staffRepo.findAll()) {
            try {
                highest = Math.max(highest, Integer.parseInt(s.getId().substring(1)));
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                // an ID in another format does not affect numbering
            }
        }
        return String.format("%s%03d", prefixOf(role), highest + 1);
    }

    private static String prefixOf(Role role) {
        switch (role) {
            case INSTRUCTOR:
                return "I";
            case FACILITIES_OFFICER:
                return "F";
            default:
                return "T";
        }
    }
}
