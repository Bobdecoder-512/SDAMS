package sdams.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sdams.admin.util.FileHandler;

/**
 * Parent class of the Manage Staff and Manage Students screens.
 * It builds the table, the search box and the Add / Update / Delete buttons once;
 * each subclass only says what goes into the table and the form.
 */
public abstract class ManagePanel extends JPanel implements ActionListener {

    protected static final String[] GENDERS = {"M", "F"};

    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField = new JTextField(20);
    private JButton searchButton = new JButton("Search");
    private JButton addButton = new JButton("Add");
    private JButton updateButton = new JButton("Update");
    private JButton deleteButton = new JButton("Delete");

    public ManagePanel(String[] columns) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cells can't be typed into; all changes go through the form
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);   // click a column header to sort

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchButton);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(addButton);
        bottom.add(updateButton);
        bottom.add(deleteButton);

        // This panel listens to all its buttons; pressing Enter in the search box also searches
        searchField.addActionListener(this);
        searchButton.addActionListener(this);
        addButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    // ----- Each subclass fills in these methods -----

    /** All table rows, read fresh from the file. Column 0 must be the ID. */
    protected abstract ArrayList<String[]> getRows();

    /** Shows the add form (id is null) or the update form. Returns true if a record was saved. */
    protected abstract boolean openForm(String id) throws IOException;

    /** Where the ID is still used in other files, e.g. "2 booking(s)". Returns "" if it is safe to delete. */
    protected abstract String findUsage(String id);

    protected abstract void deleteRecord(String id) throws IOException;

    // ----- Shared behaviour -----

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addButton) {
                if (openForm(null)) refresh();
            } else if (e.getSource() == updateButton) {
                String id = getSelectedId();
                if (id != null && openForm(id)) refresh();
            } else if (e.getSource() == deleteButton) {
                deleteSelected();
            } else {   // Search button or Enter in the search box
                refresh();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the file: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Reloads the table from the file, keeping only rows that contain the search text. */
    public void refresh() {
        String keyword = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (String[] row : getRows()) {
            if (keyword.isEmpty() || String.join(" ", row).toLowerCase().contains(keyword)) {
                model.addRow(row);
            }
        }
    }

    private void deleteSelected() throws IOException {
        String id = getSelectedId();
        if (id == null) return;

        // Other files still point to this ID; deleting it would break their records
        String usage = findUsage(id);
        if (!usage.isEmpty()) {
            JOptionPane.showMessageDialog(this, id + " cannot be deleted because it is still linked to:\n" + usage,
                    "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Delete " + id + "? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            deleteRecord(id);
            refresh();
        }
    }

    /** ID of the selected row, or null if nothing is selected. */
    private String getSelectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return null;
        }
        // After sorting, the row on screen is not the same as the row in the model, so convert it
        return (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    // ----- Helpers for the subclasses -----

    /** Shows a form in an OK / Cancel dialog. Returns true if OK was pressed. */
    protected boolean askForm(JPanel form, String title) {
        int choice = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }

    protected void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }

    /** Builds text such as "3 class(es)\n" if the ID appears in the file, or "" if it doesn't. */
    protected String usage(String fileName, int column, String id, String label) {
        int count = FileHandler.countMatches(fileName, column, id);
        return count > 0 ? count + " " + label + "\n" : "";
    }

    /** Shows "-" instead of "null" in the table. */
    protected String show(String value) {
        return value.equals("null") ? "-" : value;
    }
}