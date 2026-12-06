package sdams.gui.admin;

import java.awt.GridLayout;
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
import sdams.model.Student;
import sdams.model.enums.Gender;
import sdams.repository.BookingRepository;
import sdams.repository.PaymentRepository;
import sdams.repository.RatingRepository;
import sdams.repository.StudentRepository;
import sdams.util.DateUtil;

/**
 * Manage Students: add, view, search, edit and delete students.
 *
 * @author Sun Jizhou (TP087576)
 */
public class StudentPage extends RecordListPage {

    private final StudentRepository studentRepo;

    public StudentPage(StudentRepository studentRepo) {
        super(new String[]{"Student ID", "Name", "Contact", "Gender", "Date of Birth",
                "Enrolled On", "Emergency Contact"}, "Search by ID, name, contact...", "+ Add student");
        this.studentRepo = studentRepo;
    }

    @Override
    protected List<String[]> loadRows() {
        List<String[]> rows = new ArrayList<>();
        for (Student s : studentRepo.findAll()) {
            rows.add(new String[]{s.getId(), s.getName(), s.getContactNumber(), s.getGender().toString(),
                    DateUtil.format(s.getDateOfBirth()), DateUtil.format(s.getEnrollmentDate()),
                    show(s.getEmergencyContact())});
        }
        return rows;
    }

    @Override
    protected void openForm(String id) {
        Student existing = id == null ? null : studentRepo.findById(id).orElse(null);

        JTextField name = Inputs.textField(22);
        JPasswordField password = Inputs.passwordField(22);
        JTextField contact = Inputs.textField(22);
        JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        JTextField dob = Inputs.textField(22);
        JTextField enrolled = Inputs.textField(22);
        enrolled.setText(AdminRules.today());
        JTextField emergency = Inputs.textField(22);

        if (existing != null) {   // edit: show the current values
            name.setText(existing.getName());
            password.setText(existing.getPassword());
            contact.setText(existing.getContactNumber());
            gender.setSelectedItem(existing.getGender());
            dob.setText(DateUtil.format(existing.getDateOfBirth()));
            enrolled.setText(DateUtil.format(existing.getEnrollmentDate()));
            emergency.setText(existing.getEmergencyContact() == null ? "" : existing.getEmergencyContact());
        }

        FormField nameField = new FormField("Name", name);
        FormField passwordField = new FormField("Password", password);
        FormField contactField = new FormField("Contact No.", contact);
        FormField dobField = new FormField("Date of Birth (dd/MM/yyyy)", dob);
        FormField enrolledField = new FormField("Enrolled On (dd/MM/yyyy)", enrolled);
        FormField emergencyField = new FormField("Emergency Contact No.", emergency);

        JPanel body = new JPanel(new GridLayout(0, 2, Theme.MD, Theme.SM));
        body.setOpaque(false);
        body.add(nameField);
        body.add(passwordField);
        body.add(contactField);
        body.add(new FormField("Gender", gender));
        body.add(dobField);
        body.add(enrolledField);
        body.add(emergencyField);

        String title = existing == null ? "Add Student" : "Edit Student " + id;
        FormDialog dialog = new FormDialog(owner(), title, body, "Save");
        String[] savedId = new String[1];
        dialog.setSubmitHandler(() -> {
            String contactText = contact.getText().trim();
            String emergencyText = emergency.getText().trim();
            boolean ok = AdminRules.apply(nameField, AdminRules.nameError(name.getText().trim()));
            ok &= AdminRules.apply(passwordField, AdminRules.passwordError(new String(password.getPassword())));
            ok &= AdminRules.apply(contactField, AdminRules.phoneError("Contact number", contactText));
            ok &= AdminRules.apply(dobField, AdminRules.dateOfBirthError(dob.getText()));
            ok &= AdminRules.apply(enrolledField, AdminRules.pastDateError("Enrolment date", enrolled.getText()));
            String emergencyError = AdminRules.phoneError("Emergency contact", emergencyText);
            if (emergencyError == null && emergencyText.equals(contactText)) {
                emergencyError = "Emergency contact must be different from the student's own number.";
            }
            ok &= AdminRules.apply(emergencyField, emergencyError);
            if (!ok) {
                return false;   // keep the form open
            }

            String newId = existing == null ? studentRepo.nextId() : id;
            Student student = new Student(newId, name.getText().trim(), new String(password.getPassword()),
                    contactText, AdminRules.parseDate(enrolled.getText()), emergencyText,
                    AdminRules.parseDate(dob.getText()), (Gender) gender.getSelectedItem());
            try {
                if (existing == null) {
                    studentRepo.add(student);
                } else {
                    studentRepo.update(student);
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
        return AdminRules.usage(new BookingRepository().findAll().stream()
                        .filter(b -> b.getStudentId().equals(id)).count(), "booking(s)")
                + AdminRules.usage(new PaymentRepository().findAll().stream()
                        .filter(p -> p.getStudentId().equals(id)).count(), "payment(s)")
                + AdminRules.usage(AdminRules.countAttendance(2, id), "attendance record(s)")
                + AdminRules.usage(new RatingRepository().findAll().stream()
                        .filter(r -> r.getStudentId().equals(id)).count(), "rating(s)");
    }

    @Override
    protected void deleteRecord(String id) throws Exception {
        studentRepo.delete(id);
    }
}
