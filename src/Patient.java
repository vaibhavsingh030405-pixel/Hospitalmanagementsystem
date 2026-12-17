/** Inherits common details from Person; owns patient-specific fields. */
public final class Patient extends Person {
    private static final long serialVersionUID = 1L;
    private final int age;
    private final String gender;
    private final String bloodGroup;
    private final String reason;

    public Patient(String id, String name, String phone, int age,
                   String gender, String bloodGroup, String reason) {
        super(id, name, phone);
        if (age < 0 || age > 130) throw new IllegalArgumentException("Age must be between 0 and 130.");
        this.age = age;
        this.gender = Validators.required(gender, "Gender");
        this.bloodGroup = Validators.required(bloodGroup, "Blood group");
        this.reason = Validators.required(reason, "Reason for visit");
    }

    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public String getReason() { return reason; }
    @Override public String getRole() { return "Patient"; }
}
