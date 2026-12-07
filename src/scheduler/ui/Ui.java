package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

/**
 * The shared look of the app (colours, fonts, cards, buttons, tables) so every screen matches
 * the mockups, plus the one input-check helper used by all modules.
 */
public final class Ui {
    private Ui() { }

    // ---- special characters, written as unicode escape codes so the files compile with any encoding ----
    public static final String ARROW = "\u2192";   // right arrow
    public static final String DASH = "\u2013";    // en dash, used in ranges like 0-199
    public static final String DOT = " \u00B7 ";   // middle dot separator
    public static final String DIVIDE = "\u00F7";
    public static final String TIMES = "\u00D7";
    public static final String NONE = "\u2014";    // em dash shown before a run

    // ---- colours taken from the mockups ----
    public static final Color BG = new Color(0xE9ECF1);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD3D8E0);
    public static final Color LINE = new Color(0xE6E9EE);
    public static final Color FIELD_LINE = new Color(0xB9C1CC);
    public static final Color TEXT = new Color(0x18202B);
    public static final Color MUTED = new Color(0x4A5565);
    public static final Color SOFT = new Color(0xF5F7FA);
    public static final Color HEADER = new Color(0xF0F2F5);
    public static final Color BLUE = new Color(0x2B5CA8);
    public static final Color BLUE_DARK = new Color(0x1E4785);
    public static final Color BLUE_TINT = new Color(0xDCE6F6);
    public static final Color ORANGE = new Color(0xB4570F);
    public static final Color ORANGE_DARK = new Color(0x8A3F0A);
    public static final Color ORANGE_TINT = new Color(0xFBE3CF);
    public static final Color HIGHLIGHT = new Color(0xFFF5EC);
    public static final Color ERROR = new Color(0xB42318);
    public static final Color ERROR_TINT = new Color(0xFEF3F2);

    /** Gantt chart colours per process: {fill, border}. Process 1 gets the first pair, and so on. */
    public static final Color[][] PROCESS_COLORS = {
        {new Color(0xDCE6F6), new Color(0x2B5CA8)},
        {new Color(0xFBE3CF), new Color(0xB4570F)},
        {new Color(0xD5EFEA), new Color(0x1D7A6C)},
        {new Color(0xE8DFF3), new Color(0x6A4C9C)},
        {new Color(0xF7DCE5), new Color(0xA73C63)},
        {new Color(0xFFF1C2), new Color(0x8C6D00)},
        {new Color(0xDDEFD6), new Color(0x3F7A2B)},
        {new Color(0xE3E6EA), new Color(0x4A5565)},
    };

    // ---- fonts: Segoe UI on Windows, the standard sans-serif font elsewhere ----
    private static final String FONT_NAME = pickFont();

    private static String pickFont() {
        try {
            for (String name : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
                if (name.equals("Segoe UI")) {
                    return name;
                }
            }
        } catch (Exception ignored) {
            // fall back below
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    /** Uses the plain cross-platform look so the custom colours show the same on every PC. */
    public static void installDefaults() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine too
        }
        Font plain = font(Font.PLAIN, 14);
        String[] keys = {"Label.font", "Button.font", "TextField.font", "TextArea.font", "Table.font",
            "TableHeader.font", "RadioButton.font", "OptionPane.messageFont", "OptionPane.buttonFont"};
        for (String key : keys) {
            UIManager.put(key, plain);
        }
    }

    // =====================================================================
    // Building blocks
    // =====================================================================

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    /** Text that wraps to the width it is given (fixed text such as descriptions). */
    public static JTextArea wrapped(String text, int size, Color color) {
        JTextArea area = wrapArea(size, color);
        area.setText(text);
        return area;
    }

    /** Read-only text of any length: it wraps to whatever width it is given. */
    public static JTextArea wrapArea(int size, Color color) {
        final JTextArea area = new JTextArea() {
            @Override
            public Dimension getPreferredSize() {
                // A tiny preferred width means long text never pushes the page wider;
                // the height still follows the wrapped lines.
                return new Dimension(10, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize(); // never squeeze the text
            }
        };
        area.setEditable(false);
        area.setFocusable(false); // display only: no text cursor, not in the Tab order
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(null);
        area.setFont(font(Font.PLAIN, size));
        area.setForeground(color);
        area.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                area.revalidate(); // new width -> new number of lines -> new height
            }
        });
        return area;
    }

    /** A white card with a light rounded border. Add rows to it with addRow(). */
    public static JPanel card() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD);
        panel.setBorder(box(BORDER, 16, 18));
        return panel;
    }

    /** Line border plus inner padding. */
    public static Border box(Color line, int padTopBottom, int padSides) {
        return BorderFactory.createCompoundBorder(new LineBorder(line, 1, true),
                new EmptyBorder(padTopBottom, padSides, padTopBottom, padSides));
    }

    /** Adds a component as the next full-width row of a GridBagLayout panel. */
    public static void addRow(JPanel panel, Component component, int gapBelow) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = panel.getComponentCount();
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, gapBelow, 0);
        panel.add(component, c);
    }

    /** A title on the left and a small grey note on the right. */
    public static JPanel titleRow(String title, JLabel note) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(label(title, Font.BOLD, 16, TEXT), BorderLayout.WEST);
        row.add(note, BorderLayout.EAST);
        return row;
    }

    /** Caption above a field, with an optional hint below it. */
    public static JPanel labeled(String caption, JComponent field, JLabel hint) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(label(caption, Font.BOLD, 13, TEXT), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        if (hint != null) {
            panel.add(hint, BorderLayout.SOUTH);
        }
        return panel;
    }

    /** Grey explanation box at the bottom of an input card. */
    public static JTextArea note(String text) {
        JTextArea area = wrapped(text, 13, MUTED);
        area.setOpaque(true);
        area.setBackground(SOFT);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        return area;
    }

    /** Red message box shown under the input when something is wrong (hidden until needed). */
    public static JTextArea errorBox() {
        JTextArea area = wrapArea(13, new Color(0x8A1C12));
        area.setOpaque(true);
        area.setBackground(ERROR_TINT);
        area.setBorder(box(new Color(0xF1B5AE), 8, 10));
        area.setVisible(false);
        return area;
    }

    public static JTextField field(String text) {
        JTextField field = new JTextField(text);
        field.setFont(font(Font.PLAIN, 14));
        markField(field, false);
        return field;
    }

    /** Red border and pink background when the field has an error, normal look otherwise. */
    public static void markField(JComponent field, boolean error) {
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(error ? ERROR : FIELD_LINE, error ? 2 : 1, true),
                error ? new EmptyBorder(5, 7, 5, 7) : new EmptyBorder(6, 8, 6, 8)));
        field.setBackground(error ? ERROR_TINT : Color.WHITE);
    }

    /** Runs the action whenever the text in the field changes. */
    public static void onChange(JTextComponent field, final Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    // ---- buttons ----

    public static JButton primaryButton(String text) {
        JButton button = baseButton(text, Color.WHITE, BLUE);
        button.setFont(font(Font.BOLD, 15));
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        return button;
    }

    public static JButton button(String text) {
        JButton button = baseButton(text, TEXT, CARD);
        button.setFont(font(Font.BOLD, 14));
        button.setBorder(box(FIELD_LINE, 10, 16));
        return button;
    }

    public static JButton linkButton(String text) {
        JButton button = baseButton(text, BLUE, null);
        button.setFont(font(Font.BOLD, 14));
        button.setBorder(new EmptyBorder(10, 4, 10, 4));
        return button;
    }

    private static JButton baseButton(String text, Color foreground, Color background) {
        JButton button = new JButton(text);
        button.setForeground(foreground);
        button.setContentAreaFilled(false); // we paint a flat colour instead of the default gradient
        button.setOpaque(background != null);
        if (background != null) {
            button.setBackground(background);
        }
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** A metric tile: grey title, big value, small detail line under it. */
    public static JPanel tile(String title, JLabel value, JLabel detail) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD);
        panel.setBorder(box(BORDER, 12, 14));
        value.setFont(font(Font.BOLD, 24));
        value.setForeground(TEXT);
        detail.setFont(font(Font.PLAIN, 12));
        detail.setForeground(MUTED);
        addRow(panel, label(title, Font.PLAIN, 13, MUTED), 2);
        addRow(panel, value, 2);
        addRow(panel, detail, 0);
        return panel;
    }

    // ---- module page frame (same for all four algorithms) ----

    /** White bar at the top of a module: back link, breadcrumb, title, badge and owner. */
    public static JPanel moduleHeader(final Runnable backToMenu, String section, String title,
                                      String badge, Color badgeBack, Color badgeText, String owner) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(4, 14, 4, 20)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);
        JButton back = linkButton("\u2190 Main Menu");
        back.addActionListener(e -> backToMenu.run());
        left.add(back);
        left.add(label(section + " \u203A", Font.PLAIN, 14, MUTED));
        left.add(label(title, Font.BOLD, 18, TEXT));
        if (badge != null) {
            JLabel tag = label(badge, Font.BOLD, 12, badgeText);
            tag.setOpaque(true);
            tag.setBackground(badgeBack);
            tag.setBorder(new EmptyBorder(3, 9, 3, 9));
            left.add(tag);
        }
        bar.add(left, BorderLayout.WEST);
        bar.add(label("Module owner: " + owner, Font.PLAIN, 13, MUTED), BorderLayout.EAST);
        return bar;
    }

    /** Grey status line at the bottom of a module. */
    public static JLabel statusBar() {
        JLabel status = label(" ", Font.PLAIN, 13, MUTED);
        status.setOpaque(true);
        status.setBackground(SOFT);
        status.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(7, 20, 7, 20)));
        return status;
    }

    /** Input card on the left (fixed width), output column on the right, the whole body scrolls. */
    public static JScrollPane modulePage(JComponent input, JComponent output) {
        ScrollablePanel body = new ScrollablePanel(new BorderLayout(16, 0));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel inputHolder = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(380, super.getPreferredSize().height);
            }
        };
        inputHolder.setOpaque(false);
        inputHolder.add(input, BorderLayout.NORTH); // NORTH keeps the card at its natural height

        JPanel outputHolder = new JPanel(new BorderLayout());
        outputHolder.setOpaque(false);
        outputHolder.add(output, BorderLayout.NORTH);

        body.add(inputHolder, BorderLayout.WEST);
        body.add(outputHolder, BorderLayout.CENTER);
        return scroll(body);
    }

    public static JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(null);
        pane.getViewport().setBackground(BG);
        pane.getVerticalScrollBar().setUnitIncrement(20);
        return pane;
    }

    /** A panel that always fits the window's width and scrolls up and down when it is too tall. */
    public static class ScrollablePanel extends JPanel implements Scrollable {
        public ScrollablePanel(LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return 200; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            // stretch to fill the window when the content is shorter than the window
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    // ---- tables ----

    /** Fonts, row height and header look shared by every table. */
    public static void styleTable(JTable table, boolean numbersRight) {
        table.setFont(font(Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(BLUE_TINT);
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer(numbersRight));
    }

    /** A table with its header but without its own scroll bar (the whole page scrolls instead). */
    public static JPanel tableBox(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(table.getTableHeader(), BorderLayout.NORTH);
        panel.add(table, BorderLayout.CENTER);
        panel.setBorder(new LineBorder(BORDER, 1, true));
        return panel;
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private final boolean numbersRight;

        HeaderRenderer(boolean numbersRight) {
            this.numbersRight = numbersRight;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(font(Font.BOLD, 13));
            setBackground(HEADER);
            setForeground(TEXT);
            setHorizontalAlignment(numbersRight && column > 0 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(8, 10, 8, 10)));
            return this;
        }
    }

    /** Renderer for output tables: numbers on the right, one bold summary row, one highlighted row. */
    public static class ResultRenderer extends DefaultTableCellRenderer {
        public int summaryRow = -1;
        public int highlightRow = -1;
        private final boolean numbersRight;

        public ResultRenderer(boolean numbersRight) {
            this.numbersRight = numbersRight;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            boolean summary = row == summaryRow;
            setFont(font(summary || (numbersRight && column == 0) ? Font.BOLD : Font.PLAIN, 14));
            setForeground(TEXT);
            setBackground(summary ? SOFT : row == highlightRow ? HIGHLIGHT : CARD);
            setHorizontalAlignment(numbersRight && column > 0 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    // =====================================================================
    // Input checks and messages
    // =====================================================================

    /**
     * Checks one whole-number field.
     * Returns null when the value is fine, or the error message to show.
     */
    public static String checkWhole(String text, String what, int min, int max) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            return what + " is required.";
        }
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return what + " must be a whole number.";
        }
        if (number < min || number > max) {
            return what + " must be from " + min + " to " + max + ".";
        }
        return null;
    }

    /** Shows every problem in one dialog (like the mockup), so the user can fix them all at once. */
    public static void showErrors(Component parent, List<String> errors) {
        StringBuilder html = new StringBuilder("<html><b>Please fix the following before running:</b><ul>");
        int shown = Math.min(errors.size(), 12);
        for (int i = 0; i < shown; i++) {
            html.append("<li>").append(esc(errors.get(i))).append("</li>");
        }
        if (errors.size() > shown) {
            html.append("<li>...and ").append(errors.size() - shown).append(" more</li>");
        }
        html.append("</ul></html>");
        JOptionPane.showMessageDialog(parent, html.toString(), "Invalid input", JOptionPane.ERROR_MESSAGE);
    }

    /** Makes typed text safe to show inside HTML labels. */
    public static String esc(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Number with a fixed count of decimals, always with a dot (2.60, 78.95). */
    public static String fmt(double value, int decimals) {
        return String.format(Locale.US, "%." + decimals + "f", value);
    }
}
