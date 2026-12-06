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
import sdams.admin.model.Student;
import sdams.admin.util.FileHandler;
import sdams.admin.util.InvalidInputException;
import sdams.admin.util.Validator;

/** Manage Students: add, view, search, update and delete students. */
public class StudentPanel extends ManagePanel {

    public StudentPanel() {
        super(new String[]{"Student ID", "Name", "Contact", "Gender", "Date of Birth",
                "Enrolled On", "Emergency Contact"});
        refresh();
    }

    @Override
    protected ArrayList<String[]> getRows() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Student s : FileHandler.loadStudents()) {
            rows.add(new String[]{s.getId(), s.getName(), s.getContact(), s.getGender(), s.getDateOfBirth(),
                    s.getEnrollmentDate(), s.getEmergencyContact()});
        }
        return rows;
    }

    @Override
    protected boolean openForm(String id) throws IOException {
        ArrayList<Student> students = FileHandler.loadStudents();
        Student existing = findById(students, id);   // null when adding a new student

        JTextField nameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField();
        JTextField contactField = new JTextField();
        JComboBox<String> genderBox = new JComboBox<>(GENDERS);
        JTextField dobField = new JTextField();
        JTextField enrolledField = new JTextField(Validator.today());
        JTextField emergencyField = new JTextField();

        if (existing != null) {   // update: show the current values
            nameField.setText(existing.getName());
            passwordField.setText(existing.getPassword());
            contactField.setText(existing.getContact());
            genderBox.setSelectedItem(existing.getGender());
            dobField.setText(existing.getDateOfBirth());
            enrolledField.setText(existing.getEnrollmentDate());
            emergencyField.setText(existing.getEmergencyContact());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Contact No.:"));
        form.add(contactField);
        form.add(new JLabel("Gender:"));
        form.add(genderBox);
        form.add(new JLabel("Date of Birth (dd/MM/yyyy):"));
        form.add(dobField);
        form.add(new JLabel("Enrolled On (dd/MM/yyyy):"));
        form.add(enrolledField);
        form.add(new JLabel("Emergency Contact No.:"));
        form.add(emergencyField);

        String title = (existing == null) ? "Add Student" : "Update Student " + id;

        // Keep showing the form until the input is valid or the user presses Cancel
        while (askForm(form, title)) {
            try {
                String name = nameField.getText().trim();
                String password = new String(passwordField.getPassword());
                String contact = contactField.getText().trim();
                String gender = (String) genderBox.getSelectedItem();
                String dob = dobField.getText().trim();
                String enrolled = enrolledField.getText().trim();
                String emergency = emergencyField.getText().trim();

                Validator.checkName(name);
                Validator.checkPassword(password);
                Validator.checkPhone("Contact number", contact);
                Validator.checkDateOfBirth(dob);
                Validator.checkPastDate("Enrolment date", enrolled);
                Validator.checkPhone("Emergency contact", emergency);
                if (emergency.equals(contact)) {
                    throw new InvalidInputException("Emergency contact must be different from the student's own number.");
                }

                String newId = (existing == null) ? FileHandler.nextId(FileHandler.STUDENT_FILE, "S") : id;
                Student student = new Student(newId, name, password, contact, gender, dob, enrolled, emergency);

                if (existing == null) {
                    students.add(student);
                } else {
                    students.set(students.indexOf(existing), student);
                }
                FileHandler.saveStudents(students);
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
        return usage(FileHandler.BOOKING_FILE, 1, id, "booking(s)")
                + usage(FileHandler.PAYMENT_FILE, 1, id, "payment(s)")
                + usage(FileHandler.ATTENDANCE_FILE, 2, id, "attendance record(s)")
                + usage(FileHandler.RATING_FILE, 1, id, "rating(s)");
    }

    @Override
    protected void deleteRecord(String id) throws IOException {
        ArrayList<Student> students = FileHandler.loadStudents();
        students.remove(findById(students, id));
        FileHandler.saveStudents(students);
    }

    private Student findById(ArrayList<Student> list, String id) {
        for (Student s : list) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }
}