import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Price is per NIGHT, not per stay. Two guests in the same room type for the same
 * number of nights can legitimately pay different totals - so the quote loops.
 */
public class RatePlan {

    private final int weekendSurchargePercent;

    public RatePlan(int weekendSurchargePercent) {
        this.weekendSurchargePercent = weekendSurchargePercent;
    }

    public boolean isWeekendNight(LocalDate night) {
        DayOfWeek day = night.getDayOfWeek();
        return day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
    }

    public int nightlyRateInPaise(RoomType type, LocalDate night) {
        int base = type.baseRateInPaise();
        return isWeekendNight(night) ? base + (base * weekendSurchargePercent / 100) : base;
    }

    public int quoteInPaise(RoomType type, DateRange stay) {
        int total = 0;
        for (LocalDate night : stay.nights()) {
            total += nightlyRateInPaise(type, night);
        }
        return total;
    }
}
