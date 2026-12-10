/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.gui.manager;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Inputs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;
import sdams.model.Staff;
import sdams.model.enums.Role;
import sdams.repository.StaffRepository;

public class StaffReportPage extends BasePage {

    private static final String[] SEARCH_BY = {"All", "ID", "Name", "Role", "Gender", "Shift"};

    private final StaffRepository staffRepo = new StaffRepository();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Name", "Role", "Contact", "Gender", "Shift", "Hire Date"}, 0);

    private final JComboBox<String> searchBy = new JComboBox<>(SEARCH_BY);
    private final JTextField searchField = Inputs.textField(22);
    private final JLabel summary = new JLabel(" ");

    public StaffReportPage() {
        Inputs.setPlaceholder(searchField, "Search...");
        StyledButton searchButton = StyledButton.primary("Search");
        searchButton.addActionListener(e -> reload());
        searchField.addActionListener(e -> reload());

        setToolbar(new Toolbar().addLeft(searchBy).addLeft(searchField).addRight(searchButton));

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Card tableCard = new Card(null, 0);
        tableCard.setContent(TableStyler.scrollPane(table));

        Card summaryCard = new Card("Staff summary");
        summaryCard.setContent(summary);

        JPanel body = new JPanel(new BorderLayout(0, Theme.MD));
        body.setOpaque(false);
        body.add(summaryCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        setBody(body);
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        List<Staff> all = staffRepo.findAll();
        String key = searchField.getText().trim().toLowerCase();
        String by = (String) searchBy.getSelectedItem();

        model.setRowCount(0);
        int admin = 0, instructor = 0, facilities = 0, attendance = 0;

        for (Staff s : all) {
            Role role = s.getRole();
            if (null != role) switch (role) {
                case ADMIN:
                    admin++;
                    break;
                case INSTRUCTOR:
                    instructor++;
                    break;
                case FACILITIES_OFFICER:
                    facilities++;
                    break;
                case ATTENDANCE_OFFICER:
                    attendance++;
                    break;
                default:
                    break;
            }

            if (matches(s, by, key)) {
                model.addRow(new Object[] {
                    s.getId(), s.getName(), s.getRole(), s.getContactNumber(),
                    s.getGender(), s.getShift(), s.getDateHired()
                });
            }
        }

        summary.setText("Total staff: " + all.size()
                + "    Admin: " + admin
                + "    Instructor: " + instructor
                + "    Facilities Officer: " + facilities
                + "    Attendance Officer: " + attendance);
    }

    private boolean matches(Staff s, String by, String key) {
        if (key.isEmpty()) {
            return true;
        }
        switch (by) {
            case "ID":     return String.valueOf(s.getId()).toLowerCase().contains(key);
            case "Name":   return String.valueOf(s.getName()).toLowerCase().contains(key);
            case "Role":   return String.valueOf(s.getRole()).toLowerCase().contains(key);
            case "Gender": return String.valueOf(s.getGender()).toLowerCase().contains(key);
            case "Shift":  return String.valueOf(s.getShift()).toLowerCase().contains(key);
            default:
                return String.valueOf(s.getId()).toLowerCase().contains(key)
                    || String.valueOf(s.getName()).toLowerCase().contains(key)
                    || String.valueOf(s.getRole()).toLowerCase().contains(key);
        }
    }
}