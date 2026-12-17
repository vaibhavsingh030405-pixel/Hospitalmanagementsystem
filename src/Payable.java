import java.math.BigDecimal;

/** Interface demonstrating abstraction through a contract. */
public interface Payable {
    BigDecimal getTotal();
    boolean isPaid();
}
