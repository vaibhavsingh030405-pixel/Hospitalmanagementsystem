import javax.swing.*;

public final class PatientsPanel extends RecordPanel {
    private static final String[] GENDERS = {"Female", "Male", "Other", "Not specified"};
    private static final String[] BLOOD = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown"};

    public PatientsPanel(HospitalService service, Runnable changed) {
        super(service, "Patient", new String[]{"ID", "Patient name", "Age", "Gender", "Blood group", "Phone", "Reason for visit"}, changed);
        int[] widths = {80, 145, 65, 100, 100, 125, 165};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        refresh();
    }

    @Override protected void loadRows() {
        for (Patient p : service.getPatients())
            addRow(p.getId(), p.getName(), p.getAge(), p.getGender(), p.getBloodGroup(), p.getPhone(), p.getReason());
    }
    @Override protected void addRecord() { showEditor(null); }
    @Override protected void editRecord(String id) { showEditor(service.getPatient(id)); }
    @Override protected void deleteRecord(String id) { service.deletePatient(id); }

    private void showEditor(Patient old) {
        FormDialog f = new FormDialog();
        JTextField name = f.text("Full name", old == null ? "" : old.getName());
        JTextField phone = f.text("Phone", old == null ? "" : old.getPhone());
        JTextField age = f.text("Age", old == null ? "" : String.valueOf(old.getAge()));
        JComboBox<String> gender = f.choice("Gender", GENDERS, old == null ? "Not specified" : old.getGender());
        JComboBox<String> blood = f.choice("Blood group", BLOOD, old == null ? "Unknown" : old.getBloodGroup());
        JTextField reason = f.text("Reason for visit", old == null ? "" : old.getReason());
        if (f.showForm(this, old == null ? "Register patient" : "Edit patient " + old.getId(), () -> {
            int years = Validators.integer(age.getText(), "Age");
            String g = FormDialog.selected(gender), b = FormDialog.selected(blood);
            if (old == null) service.addPatient(name.getText(), phone.getText(), years, g, b, reason.getText());
            else service.updatePatient(old.getId(), name.getText(), phone.getText(), years, g, b, reason.getText());
        })) saved();
    }
}
