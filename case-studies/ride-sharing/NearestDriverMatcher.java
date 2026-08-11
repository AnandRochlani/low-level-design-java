import java.util.List;
import java.util.Optional;

/** Closest available driver of the right vehicle type, inside a search radius. */
public final class NearestDriverMatcher implements DriverMatcher {

    private final int radiusMetres;

    public NearestDriverMatcher(int radiusMetres) {
        this.radiusMetres = radiusMetres;
    }

    public int radiusMetres() {
        return radiusMetres;
    }

    @Override
    public String name() {
        return "nearest-first within " + radiusMetres / 1000 + " km";
    }

    @Override
    public Optional<Driver> match(Location pickup, VehicleType vehicleType,
                                  List<Driver> candidates) {
        Driver best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Driver candidate : candidates) {
            if (!candidate.isAvailable() || candidate.vehicleType() != vehicleType) {
                continue;
            }
            int distance = candidate.location().distanceMetresTo(pickup);
            if (distance <= radiusMetres && distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return Optional.ofNullable(best);
    }
}
