import java.util.List;
import java.util.Optional;

/**
 * Pick one driver for one pickup, or nobody.
 *
 * This interface is the seam where a 45-minute LLD answer stops and a
 * geospatial index starts: the candidate list arrives already filtered by
 * whatever the production system uses to find nearby cars.
 */
public interface DriverMatcher {

    String name();

    Optional<Driver> match(Location pickup, VehicleType vehicleType, List<Driver> candidates);
}
