import java.util.List;

public abstract sealed class Vehicle permits Bike, Car, Truck {

    private final String plate;

    protected Vehicle(String plate) {
        this.plate = plate;
    }

    public String plate() {
        return plate;
    }

    /** Spot types this vehicle can occupy, best fit first. */
    public abstract List<SpotType> fits();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + plate + "]";
    }
}
