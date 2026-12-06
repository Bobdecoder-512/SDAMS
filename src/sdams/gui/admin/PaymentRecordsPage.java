package sdams.gui.admin;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Dialogs;
import sdams.gui.common.Inputs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;
import sdams.model.Payment;
import sdams.model.Student;
import sdams.model.enums.PaymentStatus;
import sdams.repository.PaymentRepository;
import sdams.repository.StudentRepository;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Payment Records: view and filter the students' past payments (read only), with totals.
 *
 * @author Sun Jizhou (TP087576)
 */
public class PaymentRecordsPage extends BasePage {

    private static final String ALL = "All statuses";
    private static final int STATUS_COLUMN = 8;

    private final PaymentRepository paymentRepo;
    private final StudentRepository studentRepo;

    private final DefaultTableModel model;
    private final JTextField studentField = Inputs.textField(14);
    private final JComboBox<Object> statusBox = new JComboBox<>();
    private final JTextField fromField = Inputs.textField(9);
    private final JTextField toField = Inputs.textField(9);
    private final JLabel totalLabel = new JLabel();

    public PaymentRecordsPage(PaymentRepository paymentRepo, StudentRepository studentRepo) {
        this.paymentRepo = paymentRepo;
        this.studentRepo = studentRepo;

        model = new DefaultTableModel(new String[]{"Payment ID", "Student ID", "Student Name", "Class ID",
                "Booking ID", "Amount (RM)", "Billing Date", "Payment Date", "Status", "Method"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // payment records are read only
            }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(TableStyler.statusRenderer());

        statusBox.addItem(ALL);
        for (PaymentStatus status : PaymentStatus.values()) {
            statusBox.addItem(status);
        }
        Inputs.setPlaceholder(studentField, "Student ID / name");
        Inputs.setPlaceholder(fromField, "From dd/MM/yyyy");
        Inputs.setPlaceholder(toField, "To dd/MM/yyyy");

        StyledButton filterButton = StyledButton.primary("Filter");
        StyledButton clearButton = StyledButton.secondary("Clear");
        filterButton.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> {
            studentField.setText("");
            statusBox.setSelectedIndex(0);
            fromField.setText("");
            toField.setText("");
            loadTable();
        });
        setToolbar(new Toolbar().addLeft(studentField).addLeft(statusBox).addLeft(fromField).addLeft(toField)
                .addRight(clearButton).addRight(filterButton));

        totalLabel.setFont(Theme.FONT_BODY_BOLD);
        totalLabel.setForeground(Theme.TEXT);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(Theme.SM, Theme.MD, Theme.SM, Theme.MD));

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(TableStyler.scrollPane(table), BorderLayout.CENTER);
        content.add(totalLabel, BorderLayout.SOUTH);
        Card card = new Card(null, 0);
        card.setContent(content);
        setBody(card);
    }

    @Override
    public void onShow() {
        loadTable();   // payments may have changed in another module, so read the file again
    }

    /** Reads payment.txt and shows only the payments that match the filters. */
    private void loadTable() {
        String keyword = studentField.getText().trim().toLowerCase();
        Object status = statusBox.getSelectedItem();
        String fromText = fromField.getText().trim();
        String toText = toField.getText().trim();

        // Empty date boxes mean "no limit"; anything typed must be a real date
        LocalDate from = fromText.isEmpty() ? null : AdminRules.parseDate(fromText);
        LocalDate to = toText.isEmpty() ? null : AdminRules.parseDate(toText);
        if ((!fromText.isEmpty() && from == null) || (!toText.isEmpty() && to == null)) {
            Dialogs.error(this, "Invalid filter", "Dates must be in dd/MM/yyyy format.");
            return;
        }

        Map<String, String> names = new HashMap<>();   // student ID -> name
        for (Student s : studentRepo.findAll()) {
            names.put(s.getId(), s.getName());
        }

        model.setRowCount(0);
        double paid = 0;
        double pending = 0;
        double refunded = 0;
        for (Payment p : paymentRepo.findAll()) {
            String name = names.getOrDefault(p.getStudentId(), "-");
            LocalDate billed = p.getBillingDate();

            // Skip the payment if it fails any filter
            if (!keyword.isEmpty() && !p.getStudentId().toLowerCase().contains(keyword)
                    && !name.toLowerCase().contains(keyword)) {
                continue;
            }
            if (status != ALL && status != p.getStatus()) {
                continue;
            }
            if (from != null && (billed == null || billed.isBefore(from))) {
                continue;
            }
            if (to != null && (billed == null || billed.isAfter(to))) {
                continue;
            }

            model.addRow(new String[]{p.getId(), p.getStudentId(), name, p.getClassId(), p.getBookingId(),
                    DataFormat.formatMoney(p.getAmount()), DateUtil.format(billed),
                    p.getPaymentDate() == null ? "-" : DateUtil.format(p.getPaymentDate()),
                    p.getStatus().toString(), p.getPaymentMethod() == null ? "-" : p.getPaymentMethod()});

            // Totals are kept per status, because adding refunded money to paid money would be wrong
            switch (p.getStatus()) {
                case PAID:
                    paid += p.getAmount();
                    break;
                case PENDING:
                    pending += p.getAmount();
                    break;
                default:
                    refunded += p.getAmount();
            }
        }
        totalLabel.setText(String.format("%d payment(s)   |   Paid: %s   |   Pending: %s   |   Refunded: %s",
                model.getRowCount(), DataFormat.formatPrice(paid), DataFormat.formatPrice(pending),
                DataFormat.formatPrice(refunded)));
    }
}
