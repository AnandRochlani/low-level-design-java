import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class HourlyPricing implements PricingStrategy {

    private final Map<SpotType, Integer> ratePerHourInPaise = new EnumMap<>(SpotType.class);

    public HourlyPricing() {
        ratePerHourInPaise.put(SpotType.MOTORCYCLE, 2000);
        ratePerHourInPaise.put(SpotType.COMPACT, 4000);
        ratePerHourInPaise.put(SpotType.LARGE, 8000);
    }

    @Override
    public String name() {
        return "hourly";
    }

    @Override
    public int feeInPaise(Ticket ticket, LocalDateTime exitTime) {
        long minutes = Duration.between(ticket.entryTime(), exitTime).toMinutes();
        long hours = Math.max(1, (minutes + 59) / 60);
        return (int) (hours * ratePerHourInPaise.get(ticket.spot().type()));
    }
}
