import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

/** Shared base class for CRUD screens. Subclasses supply the entity-specific behavior. */
public abstract class RecordPanel extends JPanel {
    protected final HospitalService service;
    protected final JTable table;
    private final DefaultTableModel model;
    private final JLabel count;
    private final JTextField search;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JPanel actions;
    private final Runnable changed;
    private final String singular;

    protected RecordPanel(HospitalService service, String singular, String[] columns, Runnable changed) {
        super(new BorderLayout(0, 14));
        this.service = service; this.singular = singular; this.changed = changed;
        setOpaque(false);

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        Ui.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(0).setPreferredWidth(85);

        JPanel top = Ui.card(new BorderLayout(12, 10));
        JPanel searchBox = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search = Ui.field("");
        search.setColumns(17);
        JLabel searchLabel = Ui.caption("Search");
        searchLabel.setLabelFor(search);
        searchBox.add(searchLabel);
        searchBox.add(search);
        top.add(searchBox, BorderLayout.WEST);

        actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        JButton add = Ui.button("+ Add " + singular, Ui.TEAL, Ui.WHITE);
        JButton edit = Ui.button("Edit", Ui.BG, Ui.INK);
        JButton delete = Ui.button("Delete", new Color(253, 235, 237), Ui.DANGER);
        add.addActionListener(e -> safely(() -> addRecord()));
        edit.addActionListener(e -> safely(() -> editRecord(selectedId())));
        delete.addActionListener(e -> safely(() -> {
            String id = selectedId();
            if (JOptionPane.showConfirmDialog(this, "Delete " + singular.toLowerCase() + " " + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                deleteRecord(id);
                saved();
            }
        }));
        actions.add(add); actions.add(edit); actions.add(delete);
        top.add(actions, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        count = Ui.caption("");
        count.setBorder(new EmptyBorder(2, 3, 0, 0));
        card.add(count, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    protected void addAction(String text, Runnable action) {
        JButton button = Ui.button(text, Ui.BG, Ui.TEAL_DARK);
        button.addActionListener(e -> safely(action));
        actions.add(button);
    }
    private void safely(Runnable operation) {
        try { operation.run(); }
        catch (RuntimeException ex) { Ui.error(this, ex); }
    }
    protected String selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a " + singular.toLowerCase() + " in the table first.");
        return String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
    }
    protected final void saved() { refresh(); changed.run(); }
    protected final void addRow(Object... columns) { model.addRow(columns); }
    public final void refresh() { model.setRowCount(0); loadRows(); applyFilter(); }

    private void applyFilter() {
        String text = search.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        count.setText(table.getRowCount() + " of " + model.getRowCount() + " records  |  Select a row to edit or delete.");
    }

    protected abstract void loadRows();
    protected abstract void addRecord();
    protected abstract void editRecord(String id);
    protected abstract void deleteRecord(String id);
}
