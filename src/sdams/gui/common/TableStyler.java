package sdams.gui.common;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Gives a JTable the SDAMS look: 40px rows, light row lines, a quiet header and a
 * soft crimson selection. It only styles; it knows nothing about your data.
 *
 * Typical use:  TableStyler.style(table);  card.setContent(TableStyler.scrollPane(table));
 */
public final class TableStyler {

    private TableStyler() {
    }

    public static void style(JTable table) {
        table.setRowHeight(Theme.TABLE_ROW_HEIGHT);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.ROW_LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.WHITE);
        table.setSelectionBackground(Theme.CRIMSON_TINT);
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new PaddedRenderer(SwingConstants.LEFT));
        table.setDefaultRenderer(Number.class, new PaddedRenderer(SwingConstants.RIGHT));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(0, Theme.TABLE_ROW_HEIGHT));
    }

    /** A borderless scroll pane with slim scroll bars. */
    public static JScrollPane scrollPane(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(Theme.WHITE);
        pane.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        pane.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        return pane;
    }

    /** Use for a status column: table.getColumnModel().getColumn(i).setCellRenderer(TableStyler.statusRenderer()). */
    public static TableCellRenderer statusRenderer() {
        return new StatusRenderer();
    }

    private static final class PaddedRenderer extends DefaultTableCellRenderer {
        private final int alignment;

        PaddedRenderer(int alignment) {
            this.alignment = alignment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(alignment);
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(Theme.FONT_CAPTION_BOLD);
            setForeground(Theme.TEXT_MUTED);
            setBackground(Theme.WHITE);
            setOpaque(true);
            boolean numeric = table != null && column >= 0
                    && Number.class.isAssignableFrom(table.getColumnClass(column));
            setHorizontalAlignment(numeric ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static final class StatusRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final StatusBadge badge = new StatusBadge("");

        StatusRenderer() {
            GridBagConstraints gc = new GridBagConstraints();
            gc.anchor = GridBagConstraints.WEST;
            gc.weightx = 1;
            gc.insets = new Insets(0, 12, 0, 12);
            panel.add(badge, gc);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            badge.setStatus(value == null ? "" : value.toString());
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return panel;
        }
    }
}
