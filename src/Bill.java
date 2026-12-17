import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Contains a patient's invoice and implements the Payable contract. */
public final class Bill implements Payable, Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, patientId, description;
    private final LocalDate date;
    private final BigDecimal consultation, medicines, other;
    private final boolean paid;

    public Bill(String id, String patientId, LocalDate date, String description,
                BigDecimal consultation, BigDecimal medicines, BigDecimal other, boolean paid) {
        this.id = Validators.required(id, "ID");
        this.patientId = Validators.required(patientId, "Patient");
        this.date = Objects.requireNonNull(date, "Date is required");
        this.description = Validators.required(description, "Description");
        this.consultation = Validators.money(consultation, "Consultation", true);
        this.medicines = Validators.money(medicines, "Medicines", true);
        this.other = Validators.money(other, "Other charges", true);
        this.paid = paid;
        if (getTotal().signum() <= 0) throw new IllegalArgumentException("Bill total must be greater than zero.");
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public BigDecimal getConsultation() { return consultation; }
    public BigDecimal getMedicines() { return medicines; }
    public BigDecimal getOther() { return other; }
    @Override public BigDecimal getTotal() { return consultation.add(medicines).add(other); }
    @Override public boolean isPaid() { return paid; }
}
