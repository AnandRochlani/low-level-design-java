import java.time.LocalDate;
import java.util.List;

/**
 * A claim on ONE physical car for ONE window, picked up at one branch and dropped at another.
 * Two branch fields, not one — that single difference is what a hotel booking never has.
 */
public final class Reservation {

    private final String id;
    private final String customer;
    private final Vehicle vehicle;
    private final String pickupBranch;
    private final String dropoffBranch;
    private final DateRange window;
    private final List<AddOn> addOns;
    private final long quotedPaise;
    private final List<String> quoteLines;

    private ReservationStatus status = ReservationStatus.CONFIRMED;
    private LocalDate returnedOn;
    private long closingChargesPaise;

    Reservation(String id, String customer, Vehicle vehicle,
                String pickupBranch, String dropoffBranch, DateRange window,
                List<AddOn> addOns, long quotedPaise, List<String> quoteLines) {
        this.id = id;
        this.customer = customer;
        this.vehicle = vehicle;
        this.pickupBranch = pickupBranch;
        this.dropoffBranch = dropoffBranch;
        this.window = window;
        this.addOns = List.copyOf(addOns);
        this.quotedPaise = quotedPaise;
        this.quoteLines = List.copyOf(quoteLines);
    }

    public String id() { return id; }
    public String customer() { return customer; }
    public Vehicle vehicle() { return vehicle; }
    public String pickupBranch() { return pickupBranch; }
    public String dropoffBranch() { return dropoffBranch; }
    public DateRange window() { return window; }
    public List<AddOn> addOns() { return addOns; }
    public long quotedPaise() { return quotedPaise; }
    public List<String> quoteLines() { return quoteLines; }
    public ReservationStatus status() { return status; }
    public LocalDate returnedOn() { return returnedOn; }
    public long closingChargesPaise() { return closingChargesPaise; }

    public boolean holdsMetal() {
        return status == ReservationStatus.CONFIRMED || status == ReservationStatus.PICKED_UP;
    }

    public boolean covers(AddOn addOn) { return addOns.contains(addOn); }

    void markPickedUp() { this.status = ReservationStatus.PICKED_UP; }

    void close(LocalDate on, long charges) {
        this.status = ReservationStatus.CLOSED;
        this.returnedOn = on;
        this.closingChargesPaise = charges;
    }

    void cancel() { this.status = ReservationStatus.CANCELLED; }

    @Override
    public String toString() {
        return id + " " + customer + " " + vehicle + " " + pickupBranch + "->" + dropoffBranch + " " + window;
    }
}

enum ReservationStatus { CONFIRMED, PICKED_UP, CLOSED, CANCELLED }
