import java.time.LocalDateTime;

public interface PricingStrategy {

    String name();

    int feeInPaise(Ticket ticket, LocalDateTime exitTime);
}
