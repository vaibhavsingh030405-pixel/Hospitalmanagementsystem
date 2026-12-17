import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Aggregates the collections and ID counters in one persistable object. */
final class HospitalData implements Serializable {
    private static final long serialVersionUID = 1L;
    final List<Patient> patients = new ArrayList<>();
    final List<Doctor> doctors = new ArrayList<>();
    final List<Appointment> appointments = new ArrayList<>();
    final List<Bill> bills = new ArrayList<>();
    int nextPatient = 1, nextDoctor = 1, nextAppointment = 1, nextBill = 1;

    HospitalData copy() {
        HospitalData other = new HospitalData();
        other.patients.addAll(patients);
        other.doctors.addAll(doctors);
        other.appointments.addAll(appointments);
        other.bills.addAll(bills);
        other.nextPatient = nextPatient;
        other.nextDoctor = nextDoctor;
        other.nextAppointment = nextAppointment;
        other.nextBill = nextBill;
        return other;
    }
}
