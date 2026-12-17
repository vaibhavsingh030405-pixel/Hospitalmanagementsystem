import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import javax.swing.SwingUtilities;

/** Dependency-free checks; run from the project root with run-tests.sh / run-tests.bat. */
public final class HospitalServiceTest {
    private static int checks;
    private static void check(boolean condition, String detail) {
        if (!condition) throw new AssertionError(detail);
        checks++;
    }
    private static void rejects(Runnable operation, String detail) {
        try { operation.run(); }
        catch (IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Expected rejection: " + detail);
    }

    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("hospital-test-");
        Path file = temp.resolve("hospital.dat");
        try {
            HospitalService s = new HospitalService(new DataStore(file), false);
            check(s.getPatients().isEmpty(), "empty initial data");
            Patient p = s.addPatient("Test Patient", "9000000100", 23, "Other", "A+", "Check-up");
            Patient p2 = s.addPatient("Second Patient", "9000000101", 24, "Female", "B+", "Check-up");
            Doctor d = s.addDoctor("Test Doctor", "9000000102", "Cardiology", new BigDecimal("500"));
            Doctor d2 = s.addDoctor("Second Doctor", "9000000103", "General", new BigDecimal("600"));
            Person person = p;
            check(person.getRole().equals("Patient"), "patient polymorphism");
            person = d;
            check(person.getRole().equals("Doctor"), "doctor polymorphism");
            rejects(() -> s.addPatient("Bad", "9000000104", -1, "Other", "O+", "Check-up"), "negative age");
            rejects(() -> s.addDoctor("Bad", "123", "General", BigDecimal.TEN), "short phone");
            rejects(() -> Validators.time("24:00"), "invalid time");
            rejects(() -> Validators.date("2026-02-30"), "invalid date");
            rejects(() -> Validators.parseMoney("1.234", "Fee"), "precision validation");

            LocalDate day = LocalDate.now().plusDays(1);
            LocalTime time = LocalTime.of(11, 0);
            Appointment a = s.addAppointment(p.getId(), d.getId(), day, time, "Check-up", Appointment.Status.SCHEDULED);
            rejects(() -> s.addAppointment(p2.getId(), d.getId(), day, time, "Check-up", Appointment.Status.SCHEDULED), "doctor conflict");
            rejects(() -> s.addAppointment(p.getId(), d2.getId(), day, time, "Check-up", Appointment.Status.SCHEDULED), "patient conflict");
            rejects(() -> s.addAppointment("missing", d.getId(), day, time, "Check-up", Appointment.Status.SCHEDULED), "invalid patient");
            rejects(() -> s.deletePatient(p.getId()), "linked patient deletion");
            rejects(() -> s.deleteDoctor(d.getId()), "linked doctor deletion");

            Bill b = s.addBill(p.getId(), day, "Check-up", new BigDecimal("500"), new BigDecimal("90.25"), BigDecimal.ZERO, false);
            Payable payable = b;
            check(payable.getTotal().compareTo(new BigDecimal("590.25")) == 0, "total calculation");
            check(s.totalOutstanding().compareTo(new BigDecimal("590.25")) == 0, "outstanding balance");
            rejects(() -> s.addBill(p.getId(), day, "Invalid", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false), "zero bill");
            s.updateBill(b.getId(), p.getId(), day, "Check-up", new BigDecimal("500"), new BigDecimal("90.25"), BigDecimal.ZERO, true);
            check(s.totalOutstanding().signum() == 0, "payment update");
            check(s.totalPaid().compareTo(new BigDecimal("590.25")) == 0, "paid balance");
            s.updatePatient(p.getId(), "Updated Patient", p.getPhone(), 24, "Other", "O+", "Follow-up");
            s.updateDoctor(d.getId(), "Updated Doctor", d.getPhone(), "General", new BigDecimal("700"));
            s.updateAppointment(a.getId(), p.getId(), d.getId(), day, time, "Follow-up", Appointment.Status.CANCELLED);
            check(s.patientName(p.getId()).equals("Updated Patient"), "patient update");
            check(s.doctorName(d.getId()).equals("Updated Doctor"), "doctor update");
            Appointment next = s.addAppointment(p2.getId(), d.getId(), day, time, "New visit", Appointment.Status.SCHEDULED);

            HospitalService reopened = new HospitalService(new DataStore(file), true);
            check(reopened.getPatients().size() == 2 && reopened.getDoctors().size() == 2, "persisted people");
            check(reopened.getAppointments().size() == 2 && reopened.getBills().size() == 1, "persisted linked records");
            check(reopened.getBill(b.getId()).isPaid(), "persisted payment");
            check(reopened.getAppointment(a.getId()).getStatus() == Appointment.Status.CANCELLED, "persisted status");
            SwingUtilities.invokeAndWait(() -> {
                Ui.install();
                Runnable noOp = () -> {};
                DashboardPanel dashboard = new DashboardPanel(reopened, noOp);
                dashboard.refresh();
                PatientsPanel patients = new PatientsPanel(reopened, noOp);
                DoctorsPanel doctors = new DoctorsPanel(reopened, noOp);
                AppointmentsPanel appointments = new AppointmentsPanel(reopened, noOp);
                BillingPanel bills = new BillingPanel(reopened, noOp);
                check(patients.table.getRowCount() == 2, "patient screen loads rows");
                check(doctors.table.getRowCount() == 2, "doctor screen loads rows");
                check(appointments.table.getRowCount() == 2, "appointment screen loads rows");
                check(bills.table.getRowCount() == 1, "billing screen loads rows");
            });
            reopened.deleteAppointment(a.getId());
            reopened.deleteAppointment(next.getId());
            reopened.deleteBill(b.getId());
            reopened.deletePatient(p.getId());
            reopened.deleteDoctor(d.getId());
            check(reopened.getPatients().size() == 1 && reopened.getDoctors().size() == 1, "deletion");
            check(reopened.getAppointments().isEmpty() && reopened.getBills().isEmpty(), "linked record deletion");

            Patient extra = reopened.addPatient("Third Patient", "9000000105", 42, "Female", "Unknown", "Demo");
            check(!extra.getId().equals(p.getId()) && !extra.getId().equals(p2.getId()), "unique persistent ID");
            System.out.println("PASS: " + checks + " checks (business logic, persistence, Swing panels).");
        } finally {
            Files.deleteIfExists(file); Files.deleteIfExists(temp);
        }
    }
}
