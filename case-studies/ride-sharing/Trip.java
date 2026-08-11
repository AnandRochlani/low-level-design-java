/**
 * One ride, from request to terminal state.
 *
 * Every mutator goes through moveTo(), so there is exactly one line in the
 * program that can change a trip's state -- and it always asks the table first.
 */
public class Trip {

    private final String id;
    private final Rider rider;
    private final Location pickup;
    private final Location drop;
    private final VehicleType vehicleType;

    private TripState state = TripState.REQUESTED;
    private Driver driver;
    private int durationMinutes;
    private int fareInPaise;
    private String cancelReason;

    public Trip(String id, Rider rider, Location pickup, Location drop, VehicleType vehicleType) {
        this.id = id;
        this.rider = rider;
        this.pickup = pickup;
        this.drop = drop;
        this.vehicleType = vehicleType;
    }

    /** The one line that changes state. Illegal moves are bugs, so they throw. */
    void moveTo(TripState next) {
        if (!state.canMoveTo(next)) {
            throw new IllegalStateException(
                    id + ": cannot move " + state + " -> " + next
                            + " (legal from " + state + ": " + state.legalNext() + ")");
        }
        this.state = next;
    }

    void assignDriver(Driver assigned) {
        moveTo(TripState.MATCHED);
        this.driver = assigned;
    }

    void start() {
        moveTo(TripState.IN_PROGRESS);
    }

    void complete(int durationMinutes, int fareInPaise) {
        moveTo(TripState.COMPLETED);
        this.durationMinutes = durationMinutes;
        this.fareInPaise = fareInPaise;
    }

    void cancel(String reason) {
        moveTo(TripState.CANCELLED);
        this.cancelReason = reason;
    }

    public int distanceMetres() {
        return pickup.distanceMetresTo(drop);
    }

    public String id() {
        return id;
    }

    public Rider rider() {
        return rider;
    }

    public Location pickup() {
        return pickup;
    }

    public Location drop() {
        return drop;
    }

    public VehicleType vehicleType() {
        return vehicleType;
    }

    public TripState state() {
        return state;
    }

    public Driver driver() {
        return driver;
    }

    public int durationMinutes() {
        return durationMinutes;
    }

    public int fareInPaise() {
        return fareInPaise;
    }

    public String cancelReason() {
        return cancelReason;
    }

    @Override
    public String toString() {
        return id + "  " + rider + "  " + pickup + " -> " + drop
                + " (" + distanceMetres() + " m) [" + vehicleType + "]";
    }
}
