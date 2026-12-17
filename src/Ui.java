import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Shared colors and reusable Swing components keep screens consistent. */
public final class Ui {
    public static final Color NAVY = new Color(20, 39, 58);
    public static final Color TEAL = new Color(0, 112, 112);
    public static final Color TEAL_DARK = new Color(0, 80, 80);
    public static final Color BG = new Color(241, 245, 249);
    public static final Color WHITE = Color.WHITE;
    public static final Color INK = new Color(30, 49, 66);
    public static final Color MUTED = new Color(81, 103, 120);
    public static final Color LINE = new Color(220, 229, 236);
    public static final Color DANGER = new Color(164, 44, 55);
    private Ui() {}

    public static void install() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        for (Object key : UIManager.getDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) UIManager.put(key, font(14, Font.PLAIN));
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("ScrollPane.background", WHITE);
        UIManager.put("Label.foreground", INK);
    }

    public static Font font(int size, int style) { return new Font(Font.SANS_SERIF, style, size); }
    public static JLabel label(String text, int size, int weight, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, weight));
        label.setForeground(color);
        return label;
    }
    public static JLabel title(String text) { return label(text, 26, Font.BOLD, INK); }
    public static JLabel caption(String text) { return label(text, 13, Font.PLAIN, MUTED); }

    public static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LINE), new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    public static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color shade = getBackground();
                if (!isEnabled()) shade = new Color(232, 237, 242);
                else if (getModel().isPressed()) shade = shade.darker();
                else if (getModel().isRollover()) shade = shade.equals(WHITE) ? BG : shade.brighter();
                g.setColor(shade);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                if (isFocusOwner()) {
                    g.setColor(new Color(80, 180, 176));
                    g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 9, 9);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(font(14, Font.BOLD));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JTextField field(String value) {
        JTextField field = new JTextField(value, 22);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
            new EmptyBorder(8, 10, 8, 10)));
        field.setFont(font(14, Font.PLAIN));
        return field;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(37);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(216, 241, 240));
        table.setSelectionForeground(INK);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader header = table.getTableHeader();
        header.setFont(font(12, Font.BOLD));
        header.setBackground(new Color(230, 238, 244));
        header.setForeground(NAVY);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                if (!selected) {
                    setBackground(row % 2 == 0 ? WHITE : new Color(248, 250, 252));
                    setForeground(INK);
                }
                String status = String.valueOf(value);
                if ("SCHEDULED".equals(status) || "Paid".equals(status) || "COMPLETED".equals(status))
                    setForeground(TEAL_DARK);
                else if ("CANCELLED".equals(status) || "Unpaid".equals(status))
                    setForeground(DANGER);
                setBorder(new EmptyBorder(0, 10, 0, 8));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.getColumnModel().getColumns().asIterator().forEachRemaining(c -> c.setMinWidth(66));
    }
    public static JScrollPane scroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(WHITE);
        if (component instanceof JTable) scroll.setColumnHeaderView(((JTable) component).getTableHeader());
        return scroll;
    }

    public static String money(BigDecimal amount) {
        NumberFormat format = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return "\u20B9" + format.format(amount);
    }
    public static void error(Component parent, RuntimeException error) {
        JOptionPane.showMessageDialog(parent, error.getMessage(), "Unable to continue", JOptionPane.ERROR_MESSAGE);
    }
}
