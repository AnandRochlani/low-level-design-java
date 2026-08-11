/** A driver, their car, where they are, and whether they can be matched. */
public class Driver {

    public enum Status {
        AVAILABLE, ON_TRIP, OFFLINE
    }

    private final String id;
    private final String name;
    private final VehicleType vehicleType;
    private final int ratingHundredths;
    private Location location;
    private Status status = Status.AVAILABLE;

    public Driver(String id, String name, VehicleType vehicleType, Location location,
                  int ratingHundredths) {
        this.id = id;
        this.name = name;
        this.vehicleType = vehicleType;
        this.location = location;
        this.ratingHundredths = ratingHundredths;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public VehicleType vehicleType() {
        return vehicleType;
    }

    public Location location() {
        return location;
    }

    public int ratingHundredths() {
        return ratingHundredths;
    }

    public String ratingText() {
        return ratingHundredths / 100 + "." + String.format("%02d", ratingHundredths % 100);
    }

    public Status status() {
        return status;
    }

    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    /* Package-private: only the ride service moves a driver between states. */

    void markOnTrip() {
        status = Status.ON_TRIP;
    }

    void markAvailable() {
        status = Status.AVAILABLE;
    }

    void moveTo(Location destination) {
        this.location = destination;
    }

    @Override
    public String toString() {
        return name + "[" + vehicleType + " " + ratingText() + "*]";
    }
}
