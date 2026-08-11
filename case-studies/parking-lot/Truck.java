import java.util.List;

public final class Truck extends Vehicle {

    public Truck(String plate) {
        super(plate);
    }

    @Override
    public List<SpotType> fits() {
        return List.of(SpotType.LARGE);
    }
}
