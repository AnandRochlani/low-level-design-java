import java.util.List;

public final class Car extends Vehicle {

    public Car(String plate) {
        super(plate);
    }

    @Override
    public List<SpotType> fits() {
        return List.of(SpotType.COMPACT, SpotType.LARGE);
    }
}
