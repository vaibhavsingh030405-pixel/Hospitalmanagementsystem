import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;

public final class AppointmentsPanel extends RecordPanel {
    public AppointmentsPanel(HospitalService service, Runnable changed) {
        super(service, "Appointment", new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status", "Reason"}, changed);
        int[] widths = {80, 145, 155, 115, 75, 110, 150};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        refresh();
    }

    @Override protected void loadRows() {
        for (Appointment a : service.getAppointments())
            addRow(a.getId(), service.patientName(a.getPatientId()), service.doctorName(a.getDoctorId()),
                a.getDate(), a.getTimeText(), a.getStatus(), a.getReason());
    }
    @Override protected void addRecord() { showEditor(null); }
    @Override protected void editRecord(String id) { showEditor(service.getAppointment(id)); }
    @Override protected void deleteRecord(String id) { service.deleteAppointment(id); }

    private void showEditor(Appointment old) {
        if (service.getPatients().isEmpty() || service.getDoctors().isEmpty())
            throw new IllegalArgumentException("Register at least one patient and one doctor first.");
        FormDialog f = new FormDialog();
        JComboBox<Patient> patient = f.choice("Patient", service.getPatients().toArray(new Patient[0]),
            old == null ? null : service.getPatient(old.getPatientId()));
        JComboBox<Doctor> doctor = f.choice("Doctor", service.getDoctors().toArray(new Doctor[0]),
            old == null ? null : service.getDoctor(old.getDoctorId()));
        JTextField date = f.text("Date (YYYY-MM-DD)", old == null ? LocalDate.now().toString() : old.getDate().toString());
        JTextField time = f.text("Time (HH:mm)", old == null ? "09:00" : old.getTimeText());
        JTextField reason = f.text("Reason for visit", old == null ? "" : old.getReason());
        JComboBox<Appointment.Status> status = f.choice("Status", Appointment.Status.values(),
            old == null ? Appointment.Status.SCHEDULED : old.getStatus());
        if (f.showForm(this, old == null ? "Schedule appointment" : "Edit appointment " + old.getId(), () -> {
            String p = FormDialog.selected(patient).getId(), d = FormDialog.selected(doctor).getId();
            LocalDate day = Validators.date(date.getText());
            LocalTime when = Validators.time(time.getText());
            Appointment.Status state = FormDialog.selected(status);
            if (old == null) service.addAppointment(p, d, day, when, reason.getText(), state);
            else service.updateAppointment(old.getId(), p, d, day, when, reason.getText(), state);
        })) saved();
    }
}
