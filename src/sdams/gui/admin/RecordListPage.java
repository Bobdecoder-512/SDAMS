package sdams.gui.admin;

import java.awt.Window;
import java.util.List;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Dialogs;
import sdams.gui.common.Inputs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;

/**
 * Parent class of the Manage Staff and Manage Students screens.
 * It builds the search box, the Add / Edit / Delete buttons and the table once;
 * each subclass only says what goes into the table and the form.
 *
 * @author Sun Jizhou (TP087576)
 */
abstract class RecordListPage extends BasePage {

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = Inputs.textField(24);

    protected RecordListPage(String[] columns, String searchHint, String addLabel) {
        // Cells can't be typed into; all changes go through the form
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);   // click a column header to sort

        Inputs.setPlaceholder(searchField, searchHint);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
            }
        });

        StyledButton addButton = StyledButton.primary(addLabel);
        StyledButton editButton = StyledButton.secondary("Edit");
        StyledButton deleteButton = StyledButton.danger("Delete");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> {
            String id = selectedId();
            if (id != null) {
                openForm(id);
            }
        });
        deleteButton.addActionListener(e -> deleteSelected());
        setToolbar(new Toolbar().addLeft(searchField).addRight(deleteButton).addRight(editButton).addRight(addButton));

        Card card = new Card(null, 0);
        card.setContent(TableStyler.scrollPane(table));
        setBody(card);
    }

    // ----- Each subclass fills in these methods -----

    /** All table rows, read fresh from the file. Column 0 must be the ID. */
    protected abstract List<String[]> loadRows();

    /** Shows the add form (id is null) or the edit form for that ID. */
    protected abstract void openForm(String id);

    /** Where the ID is still used in other files, e.g. "2 booking(s)". Returns "" if it is safe to delete. */
    protected abstract String findLinks(String id);

    protected abstract void deleteRecord(String id) throws Exception;

    // ----- Shared behaviour -----

    @Override
    public void onShow() {
        reload();   // the shell calls this every time the screen is shown
    }

    /** Reloads the table from the file, keeping only rows that contain the search text. */
    protected void reload() {
        String keyword = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (String[] row : loadRows()) {
            if (keyword.isEmpty() || String.join(" ", row).toLowerCase().contains(keyword)) {
                model.addRow(row);
            }
        }
    }

    private void deleteSelected() {
        String id = selectedId();
        if (id == null) {
            return;
        }
        // Other files still point to this ID; deleting it would break their records
        String links = findLinks(id);
        if (!links.isEmpty()) {
            Dialogs.error(this, "Cannot delete " + id, id + " is still linked to:\n" + links);
            return;
        }
        if (Dialogs.confirm(this, "Delete " + id, "Delete " + id + "? This cannot be undone.", "Delete")) {
            try {
                deleteRecord(id);
                reload();
            } catch (Exception ex) {
                Dialogs.error(this, "Delete failed", ex.getMessage());
            }
        }
    }

    /** ID of the selected row, or null (with a message) if nothing is selected. */
    private String selectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            Dialogs.info(this, "No row selected", "Please select a row first.");
            return null;
        }
        // After sorting, the row on screen is not the same as the row in the model, so convert it
        return (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    // ----- Helpers for the subclasses -----

    protected Window owner() {
        return SwingUtilities.getWindowAncestor(this);
    }

    /** Shows "-" instead of an empty value in the table. */
    protected static String show(Object value) {
        return value == null ? "-" : value.toString();
    }
}
