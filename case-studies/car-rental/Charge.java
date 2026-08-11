import java.util.ArrayList;
import java.util.List;

/** Anything that contributes money to a quote, and can explain itself as printed lines. */
public interface Charge {

    long amountPaise();

    List<String> lines();

    /** Display only. Integer rupees and integer paise — no double ever touches money. */
    static String rupees(long paise) {
        long rupees = paise / 100;
        long fraction = Math.abs(paise % 100);
        return String.format("Rs.%,d.%02d", rupees, fraction);
    }

    static String line(String label, long paise) {
        return String.format("    %-28s %13s", label, rupees(paise));
    }
}

/** The bottom of every stack: the car itself, for the days booked, at the current rate rule. */
final class BaseRental implements Charge {

    private final RateStrategy rate;
    private final VehicleClass vehicleClass;
    private final DateRange window;

    BaseRental(RateStrategy rate, VehicleClass vehicleClass, DateRange window) {
        this.rate = rate;
        this.vehicleClass = vehicleClass;
        this.window = window;
    }

    @Override
    public long amountPaise() { return rate.baseChargePaise(vehicleClass, window); }

    @Override
    public List<String> lines() {
        List<String> out = new ArrayList<>();
        out.add(Charge.line(vehicleClass + " x " + window.days() + "d [" + rate.name() + "]", amountPaise()));
        return out;
    }
}
