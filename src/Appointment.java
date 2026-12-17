import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** An appointment associates one patient and one doctor using their IDs. */
public final class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Status { SCHEDULED, COMPLETED, CANCELLED }
    private final String id, patientId, doctorId, reason;
    private final LocalDate date;
    private final LocalTime time;
    private final Status status;

    public Appointment(String id, String patientId, String doctorId, LocalDate date,
                       LocalTime time, String reason, Status status) {
        this.id = Validators.required(id, "ID");
        this.patientId = Validators.required(patientId, "Patient");
        this.doctorId = Validators.required(doctorId, "Doctor");
        this.date = Objects.requireNonNull(date, "Date is required");
        this.time = Objects.requireNonNull(time, "Time is required");
        if (time.getSecond() != 0 || time.getNano() != 0)
            throw new IllegalArgumentException("Time must use HH:mm.");
        this.reason = Validators.required(reason, "Reason for visit");
        this.status = Objects.requireNonNull(status, "Status is required");
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public String getTimeText() { return time.format(DateTimeFormatter.ofPattern("HH:mm")); }
    public String getReason() { return reason; }
    public Status getStatus() { return status; }
}
