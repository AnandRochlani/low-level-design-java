import java.util.List;

public final class Bike extends Vehicle {

    public Bike(String plate) {
        super(plate);
    }

    @Override
    public List<SpotType> fits() {
        return List.of(SpotType.MOTORCYCLE, SpotType.COMPACT);
    }
}
