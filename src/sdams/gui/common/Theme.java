package sdams.gui.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import sdams.util.DateUtil;

/**
 * The single place that knows how SDAMS looks: colours, fonts, spacing, sizes and
 * a few small component factories. Nobody hard-codes a colour, font or gap
 * anywhere else; to restyle the whole application, change this file.
 *
 * <p>The first half is the SDAMS design (charcoal sidebar, crimson accent, light
 * grey pages, white cards). The "Convenience API" half keeps the names the
 * Instructor screens were written against (PRIMARY, BODY, primaryButton(),
 * styleTable(), card() ...) but backed by the same look, so every module matches.
 */
public final class Theme {

    private Theme() {
    }

    // ------------------------------------------------------------ colours
    public static final Color CHARCOAL = new Color(0x171923);          // sidebar, login brand panel
    public static final Color CHARCOAL_RAISED = new Color(0x232738);   // active sidebar item
    public static final Color CHARCOAL_HOVER = new Color(0x1D2130);    // hovered sidebar item
    public static final Color CHARCOAL_LINE = new Color(0x2C3142);     // dividers on charcoal

    public static final Color CRIMSON = new Color(0xC62828);           // primary buttons, active bar
    public static final Color CRIMSON_HOVER = new Color(0xB32424);
    public static final Color CRIMSON_PRESSED = new Color(0xA81F1F);
    public static final Color CRIMSON_TINT = new Color(0xFBEAEA);      // selected rows, soft highlights

    public static final Color PAGE_GRAY = new Color(0xF4F5F7);         // page background
    public static final Color WHITE = Color.WHITE;                     // cards, tables, dialogs
    public static final Color BORDER = new Color(0xE3E5EA);            // 1px edges
    public static final Color BORDER_STRONG = new Color(0xCBD0D8);     // input borders
    public static final Color ROW_LINE = new Color(0xEEF0F3);          // table row separators

    public static final Color TEXT = new Color(0x1F2430);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color SIDEBAR_TEXT = new Color(0xAEB4C2);
    public static final Color DANGER = new Color(0xD32F2F);            // validation errors

    // Status chips: tinted background with dark text of the same hue.
    public static final Color GREEN_BG = new Color(0xE6F4EA);
    public static final Color GREEN_FG = new Color(0x1E6B34);
    public static final Color AMBER_BG = new Color(0xFFF4E0);
    public static final Color AMBER_FG = new Color(0x8A5300);
    public static final Color RED_BG = new Color(0xFDE8E8);
    public static final Color RED_FG = new Color(0xA81F1F);
    public static final Color NEUTRAL_BG = new Color(0xEDEFF2);
    public static final Color NEUTRAL_FG = new Color(0x4B5563);

    // ------------------------------------------------------------ spacing (8-point scale)
    public static final int XS = 4;
    public static final int SM = 8;
    public static final int MD = 16;
    public static final int LG = 24;
    public static final int XL = 32;

    // ------------------------------------------------------------ sizes
    public static final int SIDEBAR_WIDTH = 240;
    public static final int TOPBAR_HEIGHT = 64;
    public static final int MENU_ITEM_HEIGHT = 44;
    public static final int BUTTON_HEIGHT = 36;
    public static final int TABLE_ROW_HEIGHT = 40;
    public static final int RADIUS_CARD = 8;
    public static final int RADIUS_CONTROL = 6;

    // ------------------------------------------------------------ fonts
    // Segoe UI is Windows-only, so fall back to Arial and finally to the JVM's sans-serif.
    private static final String FAMILY = pickFamily();
    private static final Map<String, Font> FONT_CACHE = new HashMap<String, Font>();

    /** Name of the font family in use. */
    public static final String FONT_FAMILY = FAMILY;

    public static final Font FONT_DISPLAY = font(Font.BOLD, 34);       // login headline
    public static final Font FONT_PAGE_TITLE = font(Font.BOLD, 22);
    public static final Font FONT_CARD_TITLE = font(Font.BOLD, 16);
    public static final Font FONT_BODY = font(Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = font(Font.BOLD, 14);
    public static final Font FONT_CAPTION = font(Font.PLAIN, 12);
    public static final Font FONT_CAPTION_BOLD = font(Font.BOLD, 12);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private static String pickFamily() {
        Set<String> available = new HashSet<String>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : new String[] {"Segoe UI", "Arial", "Helvetica Neue", "Liberation Sans", "DejaVu Sans"}) {
            if (available.contains(candidate)) {
                return candidate;
            }
        }
        return Font.SANS_SERIF;
    }

    /** A font in the application family. Use this instead of new Font(...). */
    public static Font font(int style, int size) {
        String key = style + ":" + size;
        Font font = FONT_CACHE.get(key);
        if (font == null) {
            font = new Font(FAMILY, style, size);
            FONT_CACHE.put(key, font);
        }
        return font;
    }

    /** The text-rendering hints the platform itself uses for Swing labels (ClearType on Windows, etc.). */
    private static Map<?, ?> desktopHints;
    private static boolean desktopHintsLoaded;

    /**
     * Turns on smooth edges and text for custom painting. Text uses the same hints as
     * ordinary Swing labels, so hand-painted text looks identical to JLabel text.
     */
    public static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        if (!desktopHintsLoaded) {
            desktopHints = (Map<?, ?>) Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
            desktopHintsLoaded = true;
        }
        if (desktopHints != null) {
            g.addRenderingHints(desktopHints);
        } else {
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        }
    }

    // ============================================================ Convenience API
    // The names the Instructor screens use. Same look, one source of truth.

    public static final Color PRIMARY = CHARCOAL;                  // headings and key figures
    public static final Color PRIMARY_LIGHT = CHARCOAL_RAISED;
    public static final Color ACCENT = CRIMSON;
    public static final Color BACKGROUND = PAGE_GRAY;
    public static final Color SURFACE = WHITE;
    public static final Color MUTED = TEXT_MUTED;
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color WARNING = new Color(0xB26A00);
    public static final Color WARNING_FILL = new Color(0xF9A825);
    public static final Color INFO = new Color(0x1565C0);
    public static final Color SELECTION = CRIMSON_TINT;
    public static final Color HEADER_ROW = PAGE_GRAY;
    public static final Color DISABLED = new Color(0xE5E7EB);

    public static final Font BODY = font(Font.PLAIN, 13);
    public static final Font BODY_BOLD = font(Font.BOLD, 13);
    public static final Font SMALL = font(Font.PLAIN, 12);
    public static final Font HEADING = font(Font.BOLD, 14);
    public static final Font TITLE = font(Font.BOLD, 20);
    public static final Font STAT = font(Font.BOLD, 26);

    public static final int WINDOW_WIDTH = 1220;
    public static final int WINDOW_HEIGHT = 800;

    /** @return the filled crimson button for the main action */
    public static JButton primaryButton(String text) {
        return StyledButton.primary(text);
    }

    /** @return a white button with a border for secondary actions */
    public static JButton secondaryButton(String text) {
        return StyledButton.secondary(text);
    }

    /** @return a crimson-outlined button for destructive actions such as cancel or delete */
    public static JButton dangerButton(String text) {
        return StyledButton.danger(text);
    }

    /**
     * Applies the common look to a table: row height, header, selection colour,
     * single-row selection, and renderers for money (Double) and dates.
     */
    public static void styleTable(JTable table) {
        TableStyler.style(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Double.class, numberRenderer("RM%.2f", "-"));
        table.setDefaultRenderer(java.time.LocalDate.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof java.time.LocalDate ? DateUtil.format((java.time.LocalDate) value) : "");
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }

    /** Sets the preferred width of each column, in order. */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /**
     * @param format  e.g. "%.1f%%"
     * @param ifEmpty text shown for null
     * @return a right-aligned renderer for numbers
     */
    public static DefaultTableCellRenderer numberRenderer(String format, String ifEmpty) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? ifEmpty : String.format(Locale.ROOT, format, value));
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        return renderer;
    }

    /**
     * Renderer for filter combo boxes whose first item is null meaning "all".
     *
     * @param allText text shown for null, e.g. "All disciplines"
     */
    public static ListCellRenderer<Object> allOptionRenderer(String allText) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? allText : value, index,
                        selected, focus);
            }
        };
    }

    /** @return a white rounded card with 12px inner padding; set its layout and add your content */
    public static JPanel card() {
        return new Card(null, 12);
    }

    /** @return the border of a plain bordered panel with the given inner padding */
    public static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    /** @return a bold section heading */
    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING);
        label.setForeground(PRIMARY);
        return label;
    }

    /** @return a grey hint label */
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    /** Makes a component transparent so the panel background shows. */
    public static <T extends JComponent> T transparent(T component) {
        component.setOpaque(false);
        return component;
    }

    // ============================================================ installation

    /**
     * Call once, first thing, on the Swing thread. Picks the cross-platform look
     * and feel (native ones often ignore custom colours) and sets default fonts.
     */
    public static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new SdamsMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            // Keep whatever look and feel is active; custom components still look right.
        }
        // Stock components use the 13px body size the Instructor screens were laid out for.
        FontUIResource body = new FontUIResource(BODY);
        String[] bodyFontKeys = {
            "Label.font", "Button.font", "ToggleButton.font", "CheckBox.font", "RadioButton.font",
            "ComboBox.font", "TextField.font", "PasswordField.font", "TextArea.font", "TextPane.font",
            "EditorPane.font", "FormattedTextField.font", "Spinner.font", "Table.font", "List.font",
            "Tree.font", "TabbedPane.font", "Menu.font", "MenuItem.font", "PopupMenu.font",
            "OptionPane.messageFont", "OptionPane.buttonFont", "TitledBorder.font"
        };
        for (String key : bodyFontKeys) {
            UIManager.put(key, body);
        }
        UIManager.put("TableHeader.font", new FontUIResource(BODY_BOLD));
        UIManager.put("ToolTip.font", new FontUIResource(FONT_CAPTION));
        UIManager.put("ToolTip.background", CHARCOAL);
        UIManager.put("ToolTip.foreground", WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("Panel.background", PAGE_GRAY);
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("ScrollBarUI", SlimScrollBarUI.class.getName()); // thin flat scroll bars everywhere
    }
}
