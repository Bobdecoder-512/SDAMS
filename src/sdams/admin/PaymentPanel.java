package sdams.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.admin.model.Payment;
import sdams.admin.model.Student;
import sdams.admin.util.FileHandler;
import sdams.admin.util.Validator;

/** Payment Records: view and filter the students' past payments (read only), with totals. */
public class PaymentPanel extends JPanel implements ActionListener {

    private DefaultTableModel model;
    private JTextField studentField = new JTextField(10);
    private JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "Paid", "Pending", "Refunded"});
    private JTextField fromField = new JTextField(8);
    private JTextField toField = new JTextField(8);
    private JButton filterButton = new JButton("Filter");
    private JButton clearButton = new JButton("Clear");
    private JLabel totalLabel = new JLabel();

    public PaymentPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(new String[]{"Payment ID", "Student ID", "Student Name", "Class ID",
                "Booking ID", "Amount (RM)", "Billing Date", "Payment Date", "Status", "Method"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // payment records are read only
            }
        };
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Student ID / Name:"));
        filters.add(studentField);
        filters.add(new JLabel("Status:"));
        filters.add(statusBox);
        filters.add(new JLabel("Billed from:"));
        filters.add(fromField);
        filters.add(new JLabel("to:"));
        filters.add(toField);
        filters.add(filterButton);
        filters.add(clearButton);

        filterButton.addActionListener(this);
        clearButton.addActionListener(this);

        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(totalLabel, BorderLayout.SOUTH);
        loadTable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == clearButton) {
            studentField.setText("");
            statusBox.setSelectedIndex(0);
            fromField.setText("");
            toField.setText("");
        }
        loadTable();   // Filter and Clear both reload the table from the file
    }

    /** Reads payment.txt and shows only the payments that match the filters. */
    private void loadTable() {
        String keyword = studentField.getText().trim().toLowerCase();
        String status = (String) statusBox.getSelectedItem();
        String fromText = fromField.getText().trim();
        String toText = toField.getText().trim();

        // Empty date boxes mean "no limit"; anything typed must be a real date
        LocalDate from = fromText.isEmpty() ? null : Validator.parseDate(fromText);
        LocalDate to = toText.isEmpty() ? null : Validator.parseDate(toText);
        if ((!fromText.isEmpty() && from == null) || (!toText.isEmpty() && to == null)) {
            JOptionPane.showMessageDialog(this, "Dates must be in dd/MM/yyyy format.", "Invalid Filter",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.setRowCount(0);
        double paid = 0, pending = 0, refunded = 0;
        ArrayList<Student> students = FileHandler.loadStudents();   // used to show student names

        for (Payment p : FileHandler.loadPayments()) {
            String name = findStudentName(students, p.getStudentId());
            LocalDate billed = Validator.parseDate(p.getBillingDate());

            // Skip the payment if it fails any filter
            if (!keyword.isEmpty() && !p.getStudentId().toLowerCase().contains(keyword)
                    && !name.toLowerCase().contains(keyword)) continue;
            if (!status.equals("All") && !status.equals(p.getStatus())) continue;
            if (from != null && (billed == null || billed.isBefore(from))) continue;
            if (to != null && (billed == null || billed.isAfter(to))) continue;

            model.addRow(new String[]{p.getId(), p.getStudentId(), name, p.getClassId(), p.getBookingId(),
                    String.format("%.2f", p.getAmount()), p.getBillingDate(),
                    p.getPaymentDate().equals("null") ? "-" : p.getPaymentDate(), p.getStatus(), p.getMethod()});

            // Totals are kept per status, because adding refunded money to paid money would be wrong
            if (p.getStatus().equals("Paid")) paid += p.getAmount();
            else if (p.getStatus().equals("Pending")) pending += p.getAmount();
            else if (p.getStatus().equals("Refunded")) refunded += p.getAmount();
        }

        totalLabel.setText(String.format("%d payment(s)   |   Paid: RM %.2f   |   Pending: RM %.2f   |   Refunded: RM %.2f",
                model.getRowCount(), paid, pending, refunded));
    }

    private String findStudentName(ArrayList<Student> students, String studentId) {
        for (Student s : students) {
            if (s.getId().equals(studentId)) return s.getName();
        }
        return "-";
    }
}