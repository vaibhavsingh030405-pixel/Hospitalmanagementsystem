import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;

/** Business layer: CRUD, ID creation, relationship checks, and saving.
 * Every successful change is written to disk before it replaces the live state.
 */
public final class HospitalService {
    private final DataStore store;
    private HospitalData data;

    public HospitalService(DataStore store, boolean seedDemo) throws IOException {
        this.store = store;
        if (store.exists()) {
            data = store.load();
        } else {
            data = new HospitalData();
            if (seedDemo) seed();
            store.save(data);
        }
    }

    private static <T> List<T> snapshot(List<T> records) {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }
    public List<Patient> getPatients() { return snapshot(data.patients); }
    public List<Doctor> getDoctors() { return snapshot(data.doctors); }
    public List<Appointment> getAppointments() { return snapshot(data.appointments); }
    public List<Bill> getBills() { return snapshot(data.bills); }

    public Patient getPatient(String id) { return find(data.patients, id, Patient::getId); }
    public Doctor getDoctor(String id) { return find(data.doctors, id, Doctor::getId); }
    public Appointment getAppointment(String id) { return find(data.appointments, id, Appointment::getId); }
    public Bill getBill(String id) { return find(data.bills, id, Bill::getId); }

    public String patientName(String id) { return getPatient(id).getName(); }
    public String doctorName(String id) { return getDoctor(id).getName(); }

    private static <T> T find(List<T> records, String id, Function<T, String> getId) {
        for (T record : records) if (getId.apply(record).equals(id)) return record;
        throw new IllegalArgumentException("Record not found: " + id);
    }
    private static <T> void replace(List<T> records, String id, T replacement, Function<T, String> getId) {
        for (int i = 0; i < records.size(); i++) {
            if (getId.apply(records.get(i)).equals(id)) {
                records.set(i, replacement);
                return;
            }
        }
        throw new IllegalArgumentException("Record not found: " + id);
    }

    private static String id(String prefix, int counter) { return String.format(Locale.ROOT, "%s-%03d", prefix, counter); }
    private void commit(HospitalData next) {
        try { store.save(next); data = next; }
        catch (IOException ex) { throw new IllegalStateException("Unable to save data: " + ex.getMessage(), ex); }
    }

    public Patient addPatient(String name, String phone, int age, String gender, String blood, String reason) {
        HospitalData next = data.copy();
        Patient patient = new Patient(id("P", next.nextPatient++), name, phone, age, gender, blood, reason);
        next.patients.add(patient); commit(next); return patient;
    }
    public void updatePatient(String id, String name, String phone, int age, String gender, String blood, String reason) {
        HospitalData next = data.copy();
        replace(next.patients, id, new Patient(id, name, phone, age, gender, blood, reason), Patient::getId);
        commit(next);
    }
    public void deletePatient(String id) {
        getPatient(id);
        if (data.appointments.stream().anyMatch(a -> a.getPatientId().equals(id)) ||
            data.bills.stream().anyMatch(b -> b.getPatientId().equals(id)))
            throw new IllegalArgumentException("Patient is linked to appointments or bills. Remove those records first.");
        HospitalData next = data.copy();
        next.patients.removeIf(p -> p.getId().equals(id)); commit(next);
    }

    public Doctor addDoctor(String name, String phone, String specialty, BigDecimal fee) {
        HospitalData next = data.copy();
        Doctor doctor = new Doctor(id("D", next.nextDoctor++), name, phone, specialty, fee);
        next.doctors.add(doctor); commit(next); return doctor;
    }
    public void updateDoctor(String id, String name, String phone, String specialty, BigDecimal fee) {
        HospitalData next = data.copy();
        replace(next.doctors, id, new Doctor(id, name, phone, specialty, fee), Doctor::getId); commit(next);
    }
    public void deleteDoctor(String id) {
        getDoctor(id);
        if (data.appointments.stream().anyMatch(a -> a.getDoctorId().equals(id)))
            throw new IllegalArgumentException("Doctor is linked to appointments. Remove those appointments first.");
        HospitalData next = data.copy();
        next.doctors.removeIf(d -> d.getId().equals(id)); commit(next);
    }

    private void validateAppointment(Appointment proposed) {
        getPatient(proposed.getPatientId()); getDoctor(proposed.getDoctorId());
        if (proposed.getStatus() == Appointment.Status.CANCELLED) return;
        for (Appointment existing : data.appointments) {
            if (existing.getId().equals(proposed.getId()) ||
                existing.getStatus() == Appointment.Status.CANCELLED) continue;
            if (existing.getDate().equals(proposed.getDate()) && existing.getTime().equals(proposed.getTime())) {
                if (existing.getDoctorId().equals(proposed.getDoctorId()))
                    throw new IllegalArgumentException("The doctor already has an appointment at this time.");
                if (existing.getPatientId().equals(proposed.getPatientId()))
                    throw new IllegalArgumentException("The patient already has an appointment at this time.");
            }
        }
    }
    public Appointment addAppointment(String patient, String doctor, LocalDate date, LocalTime time,
                                      String reason, Appointment.Status status) {
        HospitalData next = data.copy();
        Appointment a = new Appointment(id("A", next.nextAppointment++), patient, doctor, date, time, reason, status);
        validateAppointment(a); next.appointments.add(a); commit(next); return a;
    }
    public void updateAppointment(String id, String patient, String doctor, LocalDate date, LocalTime time,
                                  String reason, Appointment.Status status) {
        Appointment a = new Appointment(id, patient, doctor, date, time, reason, status);
        validateAppointment(a);
        HospitalData next = data.copy();
        replace(next.appointments, id, a, Appointment::getId); commit(next);
    }
    public void deleteAppointment(String id) {
        getAppointment(id); HospitalData next = data.copy();
        next.appointments.removeIf(a -> a.getId().equals(id)); commit(next);
    }

    public Bill addBill(String patient, LocalDate date, String description, BigDecimal consultation,
                        BigDecimal medicines, BigDecimal other, boolean paid) {
        getPatient(patient);
        HospitalData next = data.copy();
        Bill bill = new Bill(id("B", next.nextBill++), patient, date, description, consultation, medicines, other, paid);
        next.bills.add(bill); commit(next); return bill;
    }
    public void updateBill(String id, String patient, LocalDate date, String description, BigDecimal consultation,
                           BigDecimal medicines, BigDecimal other, boolean paid) {
        getPatient(patient);
        HospitalData next = data.copy();
        replace(next.bills, id, new Bill(id, patient, date, description, consultation, medicines, other, paid), Bill::getId);
        commit(next);
    }
    public void deleteBill(String id) {
        getBill(id); HospitalData next = data.copy();
        next.bills.removeIf(b -> b.getId().equals(id)); commit(next);
    }

    public BigDecimal totalOutstanding() {
        return data.bills.stream().filter(b -> !b.isPaid()).map(Payable::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalPaid() {
        return data.bills.stream().filter(Payable::isPaid).map(Payable::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** A few entirely fictional records for demonstrating the UI on first launch. */
    private void seed() {
        Patient p1 = new Patient(id("P", data.nextPatient++), "Aarav Sharma", "9000000001", 25, "Male", "O+", "General check-up");
        Patient p2 = new Patient(id("P", data.nextPatient++), "Diya Verma", "9000000002", 32, "Female", "A+", "Follow-up");
        Patient p3 = new Patient(id("P", data.nextPatient++), "Kabir Singh", "9000000003", 41, "Male", "B+", "Joint pain");
        data.patients.addAll(Arrays.asList(p1, p2, p3));
        Doctor d1 = new Doctor(id("D", data.nextDoctor++), "Dr. Meera Rao", "9000000011", "General Medicine", new BigDecimal("500"));
        Doctor d2 = new Doctor(id("D", data.nextDoctor++), "Dr. Rohan Kapoor", "9000000012", "Orthopedics", new BigDecimal("700"));
        Doctor d3 = new Doctor(id("D", data.nextDoctor++), "Dr. Sana Khan", "9000000013", "Cardiology", new BigDecimal("900"));
        data.doctors.addAll(Arrays.asList(d1, d2, d3));
        LocalDate today = LocalDate.now();
        data.appointments.add(new Appointment(id("A", data.nextAppointment++), p1.getId(), d1.getId(), today,
            LocalTime.of(10, 0), "General check-up", Appointment.Status.SCHEDULED));
        data.appointments.add(new Appointment(id("A", data.nextAppointment++), p3.getId(), d2.getId(), today.plusDays(1),
            LocalTime.of(11, 30), "Consultation", Appointment.Status.SCHEDULED));
        data.bills.add(new Bill(id("B", data.nextBill++), p2.getId(), today, "Follow-up visit",
            new BigDecimal("500"), new BigDecimal("250"), BigDecimal.ZERO, true));
        data.bills.add(new Bill(id("B", data.nextBill++), p1.getId(), today, "Check-up",
            new BigDecimal("500"), BigDecimal.ZERO, BigDecimal.ZERO, false));
    }
}
