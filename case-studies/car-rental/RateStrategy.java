/** How the base rental is priced. One method, no state — swappable at runtime. */
public interface RateStrategy {

    String name();

    long baseChargePaise(VehicleClass vehicleClass, DateRange window);

    static RateStrategy daily() { return new DailyRate(); }

    static RateStrategy weekly() { return new WeeklyRate(); }
}

/** Straight days x rate. */
final class DailyRate implements RateStrategy {

    @Override public String name() { return "daily"; }

    @Override
    public long baseChargePaise(VehicleClass vehicleClass, DateRange window) {
        return window.days() * vehicleClass.baseDailyPaise();
    }
}

/** Every whole week bills as six days. Same interface, different arithmetic. */
final class WeeklyRate implements RateStrategy {

    @Override public String name() { return "weekly"; }

    @Override
    public long baseChargePaise(VehicleClass vehicleClass, DateRange window) {
        long days = window.days();
        long chargeableDays = (days / 7) * 6 + (days % 7);
        return chargeableDays * vehicleClass.baseDailyPaise();
    }
}
