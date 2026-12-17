import javax.swing.*;
import java.math.BigDecimal;

public final class DoctorsPanel extends RecordPanel {
    public DoctorsPanel(HospitalService service, Runnable changed) {
        super(service, "Doctor", new String[]{"ID", "Doctor name", "Specialty", "Phone", "Consultation fee"}, changed);
        refresh();
    }

    @Override protected void loadRows() {
        for (Doctor d : service.getDoctors())
            addRow(d.getId(), d.getName(), d.getSpecialty(), d.getPhone(), Ui.money(d.getConsultationFee()));
    }
    @Override protected void addRecord() { showEditor(null); }
    @Override protected void editRecord(String id) { showEditor(service.getDoctor(id)); }
    @Override protected void deleteRecord(String id) { service.deleteDoctor(id); }

    private void showEditor(Doctor old) {
        FormDialog f = new FormDialog();
        JTextField name = f.text("Doctor name", old == null ? "" : old.getName());
        JTextField phone = f.text("Phone", old == null ? "" : old.getPhone());
        JTextField specialty = f.text("Specialty", old == null ? "" : old.getSpecialty());
        JTextField fee = f.text("Consultation fee (INR)", old == null ? "" : old.getConsultationFee().toPlainString());
        if (f.showForm(this, old == null ? "Add doctor" : "Edit doctor " + old.getId(), () -> {
            BigDecimal value = Validators.parseMoney(fee.getText(), "Consultation fee");
            if (old == null) service.addDoctor(name.getText(), phone.getText(), specialty.getText(), value);
            else service.updateDoctor(old.getId(), name.getText(), phone.getText(), specialty.getText(), value);
        })) saved();
    }
}
