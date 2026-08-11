import java.time.LocalDateTime;

public class FlatPricing implements PricingStrategy {

    private final int flatFeeInPaise;

    public FlatPricing(int flatFeeInPaise) {
        this.flatFeeInPaise = flatFeeInPaise;
    }

    @Override
    public String name() {
        return "flat";
    }

    @Override
    public int feeInPaise(Ticket ticket, LocalDateTime exitTime) {
        return flatFeeInPaise;
    }
}
