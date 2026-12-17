import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Centralized input validation, reused by the model and UI. */
public final class Validators {
    private Validators() {}

    public static String required(String value, String label) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(label + " is required.");
        if (value.trim().length() > 250)
            throw new IllegalArgumentException(label + " must be at most 250 characters.");
        return value.trim();
    }

    public static String phone(String value) {
        String result = required(value, "Phone");
        if (!result.matches("[+]?([0-9][0-9 ()-]{4,22}[0-9])") ||
            result.replaceAll("[^0-9]", "").length() < 7)
            throw new IllegalArgumentException("Enter a valid phone number (at least 7 digits).");
        return result;
    }

    public static int integer(String value, String label) {
        try { return Integer.parseInt(required(value, label)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(label + " must be a whole number."); }
    }

    public static BigDecimal parseMoney(String value, String label) {
        try { return money(new BigDecimal(required(value, label)), label, true); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(label + " must be a valid amount."); }
    }

    public static BigDecimal money(BigDecimal value, String label, boolean allowZero) {
        if (value == null || value.signum() < 0 || (!allowZero && value.signum() == 0))
            throw new IllegalArgumentException(label + " must be " + (allowZero ? "non-negative." : "positive."));
        if (value.compareTo(new BigDecimal("100000000")) > 0)
            throw new IllegalArgumentException(label + " is too large.");
        try { return value.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException ex) { throw new IllegalArgumentException(label + " can have at most two decimal places."); }
    }

    public static LocalDate date(String value) {
        try { return LocalDate.parse(required(value, "Date")); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Enter a real date in YYYY-MM-DD format."); }
    }

    public static LocalTime time(String value) {
        String input = required(value, "Time");
        if (!input.matches("[0-9]{2}:[0-9]{2}")) throw new IllegalArgumentException("Enter time in 24-hour HH:mm format.");
        try { return LocalTime.parse(input, DateTimeFormatter.ISO_LOCAL_TIME); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Enter a valid 24-hour time (HH:mm)."); }
    }
}
