public class ParkingSpot {

    private final String id;
    private final int floorNumber;
    private final SpotType type;
    private Vehicle occupant;

    public ParkingSpot(String id, int floorNumber, SpotType type) {
        this.id = id;
        this.floorNumber = floorNumber;
        this.type = type;
    }

    public String id() {
        return id;
    }

    public int floorNumber() {
        return floorNumber;
    }

    public SpotType type() {
        return type;
    }

    public boolean isFree() {
        return occupant == null;
    }

    /** Package-private: only the lot may occupy a spot. */
    void assign(Vehicle vehicle) {
        if (occupant != null) {
            throw new IllegalStateException(id + " already taken by " + occupant);
        }
        this.occupant = vehicle;
    }

    /** Package-private: only the lot may free a spot. */
    void release() {
        this.occupant = null;
    }
}
