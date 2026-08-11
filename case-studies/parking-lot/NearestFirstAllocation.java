import java.util.List;
import java.util.Optional;

/**
 * Best fit first, then nearest: walk the vehicle's preferred spot types in order,
 * and for each type scan floors bottom-up and spots in installed order.
 */
public class NearestFirstAllocation implements SpotAllocationStrategy {

    @Override
    public String name() {
        return "nearest-first";
    }

    @Override
    public Optional<ParkingSpot> allocate(List<Floor> floors, Vehicle vehicle) {
        for (SpotType wanted : vehicle.fits()) {
            for (Floor floor : floors) {
                for (ParkingSpot spot : floor.spots()) {
                    if (spot.type() == wanted && spot.isFree()) {
                        return Optional.of(spot);
                    }
                }
            }
        }
        return Optional.empty();
    }
}
