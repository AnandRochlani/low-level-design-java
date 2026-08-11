import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The one object that owns drivers and trips, and the only object allowed to
 * move either of them. Matching policy and pricing policy are both injected,
 * and both are swappable at runtime.
 */
public class RideService {

    private static final int CANCEL_FEE_AFTER_MATCH_PAISE = 3000;

    private final List<Driver> drivers = new ArrayList<>();
    private final List<Trip> trips = new ArrayList<>();
    private DriverMatcher matcher;
    private FareStrategy fare;
    private int nextTripId = 1;

    public RideService(DriverMatcher matcher, FareStrategy fare) {
        this.matcher = matcher;
        this.fare = fare;
    }

    public void register(Driver driver) {
        drivers.add(driver);
    }

    public void useMatcher(DriverMatcher newMatcher) {
        this.matcher = newMatcher;
        System.out.println("  matcher switched to \"" + newMatcher.name() + "\"");
    }

    public void useFare(FareStrategy newFare) {
        this.fare = newFare;
        System.out.println("  pricing switched to \"" + newFare.name() + "\"");
    }

    /**
     * Create the trip, ask the matcher, assign. No driver is not an exception --
     * it is an empty Optional, and the caller decides what to tell the rider.
     */
    public Optional<Trip> requestRide(Rider rider, Location pickup, Location drop,
                                      VehicleType vehicleType) {
        Optional<Driver> found = matcher.match(pickup, vehicleType, drivers);
        if (found.isEmpty()) {
            System.out.println("  ! NO DRIVER - no free " + vehicleType + " for "
                    + pickup + " under \"" + matcher.name() + "\"");
            return Optional.empty();
        }
        Trip trip = new Trip(nextTripId(), rider, pickup, drop, vehicleType);
        Driver driver = found.get();
        trip.assignDriver(driver);
        driver.markOnTrip();
        trips.add(trip);
        System.out.println("  " + trip);
        System.out.println("    matched " + driver + " "
                + driver.location().distanceMetresTo(pickup) + " m away"
                + "   REQUESTED -> " + trip.state());
        return Optional.of(trip);
    }

    public void startTrip(Trip trip) {
        TripState before = trip.state();
        trip.start();
        System.out.println("    " + before + " -> " + trip.state()
                + "   driver " + trip.driver().name() + " is " + trip.driver().status());
    }

    public int completeTrip(Trip trip, int durationMinutes) {
        TripState before = trip.state();
        int amount = fare.fareInPaise(trip.vehicleType(), trip.distanceMetres(), durationMinutes);
        trip.complete(durationMinutes, amount);
        Driver driver = trip.driver();
        driver.moveTo(trip.drop());
        driver.markAvailable();
        System.out.println("    " + before + " -> " + trip.state()
                + "   " + trip.distanceMetres() + " m in " + durationMinutes + " min"
                + "   [" + fare.name() + "] fare = " + Money.format(amount));
        return amount;
    }

    /** Cancelling after a match costs the rider; before a match it is free. */
    public int cancelTrip(Trip trip, String reason) {
        TripState before = trip.state();
        int fee = before == TripState.MATCHED ? CANCEL_FEE_AFTER_MATCH_PAISE : 0;
        trip.cancel(reason);
        Driver driver = trip.driver();
        if (driver != null) {
            driver.markAvailable();
        }
        System.out.println("    " + before + " -> " + trip.state()
                + "   \"" + reason + "\"   fee = " + Money.format(fee));
        if (driver != null) {
            System.out.println("    " + driver.name() + " released -> " + driver.status());
        }
        return fee;
    }

    public List<Driver> drivers() {
        return List.copyOf(drivers);
    }

    public List<Trip> trips() {
        return List.copyOf(trips);
    }

    public DriverMatcher matcher() {
        return matcher;
    }

    private String nextTripId() {
        return String.format("T-%03d", nextTripId++);
    }
}
