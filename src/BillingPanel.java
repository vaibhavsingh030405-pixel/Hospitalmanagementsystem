import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class BillingPanel extends RecordPanel {
    public BillingPanel(HospitalService service, Runnable changed) {
        super(service, "Bill", new String[]{"ID", "Patient", "Date", "Description", "Total", "Status"}, changed);
        addAction("View invoice", () -> viewInvoice(service.getBill(selectedId())));
        refresh();
    }
    @Override protected void loadRows() {
        for (Bill b : service.getBills())
            addRow(b.getId(), service.patientName(b.getPatientId()), b.getDate(), b.getDescription(),
                Ui.money(b.getTotal()), b.isPaid() ? "Paid" : "Unpaid");
    }
    @Override protected void addRecord() { showEditor(null); }
    @Override protected void editRecord(String id) { showEditor(service.getBill(id)); }
    @Override protected void deleteRecord(String id) { service.deleteBill(id); }

    private void showEditor(Bill old) {
        if (service.getPatients().isEmpty()) throw new IllegalArgumentException("Register a patient first.");
        FormDialog f = new FormDialog();
        JComboBox<Patient> patient = f.choice("Patient", service.getPatients().toArray(new Patient[0]),
            old == null ? null : service.getPatient(old.getPatientId()));
        JTextField date = f.text("Date (YYYY-MM-DD)", old == null ? LocalDate.now().toString() : old.getDate().toString());
        JTextField description = f.text("Description", old == null ? "" : old.getDescription());
        JTextField consult = f.text("Consultation (INR)", old == null ? "0.00" : old.getConsultation().toPlainString());
        JTextField medicines = f.text("Medicines (INR)", old == null ? "0.00" : old.getMedicines().toPlainString());
        JTextField other = f.text("Other charges (INR)", old == null ? "0.00" : old.getOther().toPlainString());
        JComboBox<String> status = f.choice("Payment status", new String[]{"Unpaid", "Paid"}, old != null && old.isPaid() ? "Paid" : "Unpaid");
        if (f.showForm(this, old == null ? "Create bill" : "Edit bill " + old.getId(), () -> {
            String p = FormDialog.selected(patient).getId();
            LocalDate day = Validators.date(date.getText());
            BigDecimal c = Validators.parseMoney(consult.getText(), "Consultation");
            BigDecimal m = Validators.parseMoney(medicines.getText(), "Medicines");
            BigDecimal o = Validators.parseMoney(other.getText(), "Other charges");
            boolean paid = "Paid".equals(FormDialog.selected(status));
            if (old == null) service.addBill(p, day, description.getText(), c, m, o, paid);
            else service.updateBill(old.getId(), p, day, description.getText(), c, m, o, paid);
        })) saved();
    }

    private void viewInvoice(Bill bill) {
        JPanel invoice = Ui.card(new BorderLayout(0, 12));
        invoice.add(Ui.title("Invoice " + bill.getId()), BorderLayout.NORTH);
        JTextArea details = new JTextArea(
            "HOSPITAL MANAGEMENT SYSTEM\n\n" +
            "Patient: " + service.patientName(bill.getPatientId()) + " (" + bill.getPatientId() + ")\n" +
            "Date: " + bill.getDate() + "\n" +
            "Description: " + bill.getDescription() + "\n\n" +
            "Consultation: " + Ui.money(bill.getConsultation()) + "\n" +
            "Medicines:    " + Ui.money(bill.getMedicines()) + "\n" +
            "Other:        " + Ui.money(bill.getOther()) + "\n\n" +
            "TOTAL:        " + Ui.money(bill.getTotal()) + "\n" +
            "STATUS:       " + (bill.isPaid() ? "PAID" : "UNPAID"), 13, 40);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(Ui.font(15, Font.PLAIN));
        details.setBackground(Ui.WHITE);
        invoice.add(Ui.scroll(details), BorderLayout.CENTER);
        JButton print = Ui.button("Print invoice", Ui.TEAL, Ui.WHITE);
        print.addActionListener(e -> {
            try { details.print(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage()); }
        });
        JPanel bottom = Ui.transparent(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(print);
        invoice.add(bottom, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, invoice, "Invoice", JOptionPane.PLAIN_MESSAGE);
    }
}
