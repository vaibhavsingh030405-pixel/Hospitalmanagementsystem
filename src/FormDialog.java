import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** A reusable modal form. Invalid inputs stay open for correction. */
public final class FormDialog extends JPanel {
    private int row = 0;

    public FormDialog() {
        super(new GridBagLayout());
        setBackground(Ui.WHITE);
        setBorder(new EmptyBorder(10, 12, 10, 12));
    }

    public JTextField text(String label, String value) {
        JTextField field = Ui.field(value);
        addRow(label, field);
        return field;
    }

    public <T> JComboBox<T> choice(String label, T[] values, T selected) {
        JComboBox<T> box = new JComboBox<>(values);
        if (selected != null) box.setSelectedItem(selected);
        box.setPreferredSize(new Dimension(280, 34));
        addRow(label, box);
        return box;
    }

    private void addRow(String label, JComponent field) {
        JLabel name = Ui.label(label, 13, Font.BOLD, Ui.INK);
        name.setLabelFor(field);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 0, 5, 16);
        add(name, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(5, 0, 5, 0);
        add(field, c);
    }

    public boolean showForm(Component owner, String title, Runnable save) {
        while (true) {
            int result = JOptionPane.showConfirmDialog(owner, this, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return false;
            try { save.run(); return true; }
            catch (RuntimeException ex) { Ui.error(owner, ex); }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T selected(JComboBox<T> box) {
        T value = (T) box.getSelectedItem();
        if (value == null) throw new IllegalArgumentException("Choose a value from the list.");
        return value;
    }
}
