import java.math.BigDecimal;

/** Inherits identity and contact data; adds specialty and consultation fee. */
public final class Doctor extends Person {
    private static final long serialVersionUID = 1L;
    private final String specialty;
    private final BigDecimal consultationFee;

    public Doctor(String id, String name, String phone, String specialty, BigDecimal consultationFee) {
        super(id, name, phone);
        this.specialty = Validators.required(specialty, "Specialty");
        this.consultationFee = Validators.money(consultationFee, "Consultation fee", true);
    }

    public String getSpecialty() { return specialty; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    @Override public String getRole() { return "Doctor"; }
}
