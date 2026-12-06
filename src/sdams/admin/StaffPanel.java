package sdams.admin;

import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sdams.admin.model.AttendanceOfficer;
import sdams.admin.model.FacilitiesOfficer;
import sdams.admin.model.Instructor;
import sdams.admin.model.Staff;
import sdams.admin.util.FileHandler;
import sdams.admin.util.InvalidInputException;
import sdams.admin.util.Validator;

/** Manage Staff: add, view, search, update and delete instructors, facilities and attendance officers. */
public class StaffPanel extends ManagePanel {

    // Same position in each array = same role
    private static final String[] ROLES = {"Instructor", "Facilities Officer", "Attendance Officer"};
    private static final String[] ROLE_NAMES = {"Instructor", "Facilities Officer", "Attendance Officer"};
    private static final String[] ID_PREFIXES = {"I", "F", "T"};
    private static final String[] SHIFTS = {"Morning", "Noon"};
    // Same values as the Discipline enum used by the Instructor module
    private static final String[] SPECIALIZATIONS = {"Karate", "Taekwondo", "Muay Thai", "Judo"};

    public StaffPanel() {
        super(new String[]{"Staff ID", "Name", "Role", "Contact", "Gender", "Date Hired",
                "Shift", "Specialization", "Experience (yrs)"});
        refresh();
    }

    @Override
    protected ArrayList<String[]> getRows() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Staff s : FileHandler.loadStaff()) {
            if (s.canBeManagedByAdmin()) {   // admin and manager accounts are not shown
                rows.add(new String[]{s.getId(), s.getName(), s.getRole(), s.getContact(), s.getGender(),
                        s.getDateHired(), show(s.getShift()), show(s.getSpecialization()), show(s.getExperience())});
            }
        }
        return rows;
    }

    @Override
    protected boolean openForm(String id) throws IOException {
        ArrayList<Staff> staffList = FileHandler.loadStaff();
        Staff existing = findById(staffList, id);   // null when adding a new staff member

        JTextField nameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleBox = new JComboBox<>(ROLE_NAMES);
        JTextField contactField = new JTextField();
        JComboBox<String> genderBox = new JComboBox<>(GENDERS);
        JTextField hiredField = new JTextField(Validator.today());
        JComboBox<String> shiftBox = new JComboBox<>(SHIFTS);
        JComboBox<String> specializationField = new JComboBox<>(SPECIALIZATIONS);
        JTextField yearsField = new JTextField("0");

        if (existing != null) {   // update: show the current values
            nameField.setText(existing.getName());
            passwordField.setText(existing.getPassword());
            roleBox.setSelectedIndex(indexOf(ROLES, existing.getRole()));
            roleBox.setEnabled(false);   // the role decides the ID prefix, so it can't be changed
            contactField.setText(existing.getContact());
            genderBox.setSelectedItem(existing.getGender());
            hiredField.setText(existing.getDateHired());
            shiftBox.setSelectedItem(existing.getShift());
            if (existing instanceof Instructor) {
                specializationField.setSelectedItem(existing.getSpecialization());
                yearsField.setText(existing.getExperience());
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Role:"));
        form.add(roleBox);
        form.add(new JLabel("Contact No.:"));
        form.add(contactField);
        form.add(new JLabel("Gender:"));
        form.add(genderBox);
        form.add(new JLabel("Date Hired (dd/MM/yyyy):"));
        form.add(hiredField);
        form.add(new JLabel("Shift (facilities / attendance):"));
        form.add(shiftBox);
        form.add(new JLabel("Specialization (instructor):"));
        form.add(specializationField);
        form.add(new JLabel("Years of Experience (instructor):"));
        form.add(yearsField);

        String title = (existing == null) ? "Add Staff" : "Update Staff " + id;

        // Keep showing the form until the input is valid or the user presses Cancel
        while (askForm(form, title)) {
            try {
                String name = nameField.getText().trim();
                String password = new String(passwordField.getPassword());
                String contact = contactField.getText().trim();
                String gender = (String) genderBox.getSelectedItem();
                String hired = hiredField.getText().trim();
                String shift = (String) shiftBox.getSelectedItem();
                String specialization = (String) specializationField.getSelectedItem();
                String years = yearsField.getText().trim();
                int role = roleBox.getSelectedIndex();

                Validator.checkName(name);
                Validator.checkPassword(password);
                Validator.checkPhone("Contact number", contact);
                Validator.checkPastDate("Date hired", hired);

                String newId = (existing == null) ? FileHandler.nextId(FileHandler.STAFF_FILE, ID_PREFIXES[role]) : id;

                // Parent type, child object: whichever role is chosen, it is stored as a Staff
                Staff staff;
                if (role == 0) {
                    Validator.checkText("Specialization", specialization);
                    Validator.checkNumber("Years of experience", years, 0, 60);
                    staff = new Instructor(newId, name, password, contact, gender, hired,
                            specialization, Integer.parseInt(years));
                } else if (role == 1) {
                    staff = new FacilitiesOfficer(newId, name, password, contact, gender, hired, shift);
                } else {
                    staff = new AttendanceOfficer(newId, name, password, contact, gender, hired, shift);
                }

                if (existing == null) {
                    staffList.add(staff);
                } else {
                    staffList.set(staffList.indexOf(existing), staff);
                }
                FileHandler.saveStaff(staffList);
                JOptionPane.showMessageDialog(this, newId + " - " + name + " has been saved.");
                return true;
            } catch (InvalidInputException ex) {
                showWarning(ex.getMessage());
            }
        }
        return false;
    }

    @Override
    protected String findUsage(String id) {
        String result = "";
        if (id.startsWith("I")) {        // instructors are used by classes, ratings and problem reports
            result += usage(FileHandler.SCHEDULE_FILE, 2, id, "class(es)");
            result += usage(FileHandler.RATING_FILE, 2, id, "rating(s)");
            result += usage(FileHandler.PROBLEM_FILE, 2, id, "facility problem report(s)");
        } else if (id.startsWith("T")) { // attendance officers are used by attendance records
            result += usage(FileHandler.ATTENDANCE_FILE, 6, id, "attendance record(s)");
        }
        return result;                   // facilities officers are not linked to any other file
    }

    @Override
    protected void deleteRecord(String id) throws IOException {
        ArrayList<Staff> staffList = FileHandler.loadStaff();
        staffList.remove(findById(staffList, id));
        FileHandler.saveStaff(staffList);
    }

    private Staff findById(ArrayList<Staff> list, String id) {
        for (Staff s : list) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }

    private int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return 0;
    }
}