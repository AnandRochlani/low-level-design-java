import java.util.ArrayList;
import java.util.List;

/**
 * Decorator. Every add-on wraps the charge beneath it and adds its own money on top.
 *
 * <p>Read {@link PercentAddOn} before you decide this pattern was worth it: it is the only
 * add-on whose price depends on what is underneath, and it is therefore the only reason
 * a plain list of line items would not have done the job.
 */
public abstract class AddOnCharge implements Charge {

    protected final Charge inner;
    protected final AddOn addOn;

    protected AddOnCharge(Charge inner, AddOn addOn) {
        this.inner = inner;
        this.addOn = addOn;
    }

    protected abstract long ownAmountPaise();

    @Override
    public final long amountPaise() { return inner.amountPaise() + ownAmountPaise(); }

    @Override
    public final List<String> lines() {
        List<String> out = new ArrayList<>(inner.lines());
        out.add(Charge.line("+ " + addOn.label(), ownAmountPaise()));
        return out;
    }

    /** The one place that knows how each add-on is priced. */
    public static Charge wrap(Charge inner, AddOn addOn, long days) {
        return switch (addOn.pricing()) {
            case PER_DAY -> new PerDayAddOn(inner, addOn, days);
            case FLAT    -> new FlatAddOn(inner, addOn);
            case PERCENT -> new PercentAddOn(inner, addOn);
        };
    }
}

/** The optional extras a customer can stack on a booking. */
enum AddOn {

    CHILD_SEAT("child seat", Pricing.PER_DAY, 25_000),
    GPS("GPS unit", Pricing.PER_DAY, 15_000),
    ADDITIONAL_DRIVER("additional driver", Pricing.FLAT, 30_000),
    DAMAGE_WAIVER("damage waiver", Pricing.PERCENT, 18);

    enum Pricing { PER_DAY, FLAT, PERCENT }

    private final String label;
    private final Pricing pricing;
    private final long amount;

    AddOn(String label, Pricing pricing, long amount) {
        this.label = label;
        this.pricing = pricing;
        this.amount = amount;
    }

    String label() { return label; }
    Pricing pricing() { return pricing; }
    long amount() { return amount; }
}

final class PerDayAddOn extends AddOnCharge {

    private final long days;

    PerDayAddOn(Charge inner, AddOn addOn, long days) {
        super(inner, addOn);
        this.days = days;
    }

    @Override
    protected long ownAmountPaise() { return days * addOn.amount(); }
}

final class FlatAddOn extends AddOnCharge {

    FlatAddOn(Charge inner, AddOn addOn) { super(inner, addOn); }

    @Override
    protected long ownAmountPaise() { return addOn.amount(); }
}

/** The awkward one: priced off the running subtotal, which makes stacking order matter. */
final class PercentAddOn extends AddOnCharge {

    PercentAddOn(Charge inner, AddOn addOn) { super(inner, addOn); }

    @Override
    protected long ownAmountPaise() {
        return (inner.amountPaise() * addOn.amount() + 50) / 100;
    }
}
