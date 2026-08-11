import java.util.List;
import java.util.Optional;

public interface SpotAllocationStrategy {

    String name();

    Optional<ParkingSpot> allocate(List<Floor> floors, Vehicle vehicle);
}
