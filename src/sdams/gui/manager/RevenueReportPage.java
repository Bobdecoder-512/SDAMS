/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.gui.manager;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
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
import sdams.model.enums.PaymentStatus;
import sdams.repository.PaymentRepository;

public class RevenueReportPage extends BasePage {

    private final PaymentRepository paymentRepo = new PaymentRepository();
    private final DefaultTableModel model = new DefaultTableModel(new String[] {
        "Payment ID", "Student ID", "Class ID", "Amount", "Billing Date",
        "Payment Date", "Status", "Payment Method"}, 0);

    private final JTextField yearField = Inputs.textField(8);
    private final JTextField monthField = Inputs.textField(6);

    private final JLabel totalPaid = new JLabel();
    private final JLabel totalOutstanding = new JLabel();
    private final JLabel highestPaid = new JLabel();
    private final JLabel lowestPaid = new JLabel();
    private final JLabel numPaid = new JLabel();
    private final JLabel numOutstanding = new JLabel();

    public RevenueReportPage() {
        Inputs.setPlaceholder(yearField, "Year e.g. 2026");
        Inputs.setPlaceholder(monthField, "Month 1-12");

        StyledButton generate = StyledButton.primary("Generate");
        generate.addActionListener(e -> generate());
        StyledButton clear = StyledButton.secondary("Clear");
        clear.addActionListener(e -> {
            yearField.setText("");
            monthField.setText("");
            generate();
        });

        setToolbar(new Toolbar()
                .addLeft(yearField).addLeft(monthField)
                .addRight(clear).addRight(generate));

        JPanel stats = new JPanel(new GridLayout(0, 2, Theme.MD, Theme.SM));
        stats.setOpaque(false);
        stats.add(totalPaid);
        stats.add(totalOutstanding);
        stats.add(highestPaid);
        stats.add(lowestPaid);
        stats.add(numPaid);
        stats.add(numOutstanding);
        Card summaryCard = new Card("Revenue summary");
        summaryCard.setContent(stats);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Card tableCard = new Card(null, 0);
        tableCard.setContent(TableStyler.scrollPane(table));

        JPanel body = new JPanel(new BorderLayout(0, Theme.MD));
        body.setOpaque(false);
        body.add(summaryCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        setBody(body);
    }

    @Override
    public void onShow() {
        generate();
    }

    private void generate() {
        Integer year = parseOrNull(yearField.getText());
        Integer month = parseOrNull(monthField.getText());
        boolean yearBad = !yearField.getText().trim().isEmpty() && year == null;
        boolean monthBad = !monthField.getText().trim().isEmpty() && month == null;
        if (yearBad || monthBad) {
            Dialogs.error(this, "Invalid input", "Year and month must be numbers.");
            return;
        }

        model.setRowCount(0);
        double paidSum = 0, outstandingSum = 0;
        double highest = 0, lowest = Double.MAX_VALUE;
        int paidCount = 0, outstandingCount = 0;

        List<Payment> all = paymentRepo.findAll();
        for (Payment p : all) {
            LocalDate paid = p.getPaymentDate();
            if (paid == null) {
                continue;
            }
            if (year != null && paid.getYear() != year) continue;
            if (month != null && paid.getMonthValue() != month) continue;

            double amount = p.getAmount();
            model.addRow(new Object[] {
                p.getId(), p.getStudentId(), p.getClassId(), amount,
                p.getBillingDate(), paid, p.getStatus(), p.getPaymentMethod()
            });

            if (p.getStatus() == PaymentStatus.PAID) {
                paidSum += amount;
                paidCount++;
                highest = Math.max(highest, amount);
                lowest = Math.min(lowest, amount);
            } else if (p.getStatus() == PaymentStatus.PENDING) {
                outstandingSum += amount;
                outstandingCount++;
            }
        }

        if (paidCount == 0) {
            lowest = 0;
        }
        totalPaid.setText("Total paid: RM " + String.format("%.2f", paidSum));
        totalOutstanding.setText("Total outstanding: RM " + String.format("%.2f", outstandingSum));
        highestPaid.setText("Highest payment: RM " + String.format("%.2f", highest));
        lowestPaid.setText("Lowest payment: RM " + String.format("%.2f", lowest));
        numPaid.setText("Completed payments: " + paidCount);
        numOutstanding.setText("Outstanding payments: " + outstandingCount);
    }

    private static Integer parseOrNull(String text) {
        String t = text.trim();
        if (t.isEmpty()) return null;
        try {
            return Integer.valueOf(t);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}