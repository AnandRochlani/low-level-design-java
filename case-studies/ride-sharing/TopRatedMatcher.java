import java.util.List;
import java.util.Optional;

/**
 * Highest-rated available driver inside a tighter radius; nearest wins a tie.
 * A second policy added as a new file -- nothing else in the program changed.
 */
public final class TopRatedMatcher implements DriverMatcher {

    private final int radiusMetres;

    public TopRatedMatcher(int radiusMetres) {
        this.radiusMetres = radiusMetres;
    }

    @Override
    public String name() {
        return "top-rated within " + radiusMetres / 1000 + " km";
    }

    @Override
    public Optional<Driver> match(Location pickup, VehicleType vehicleType,
                                  List<Driver> candidates) {
        Driver best = null;
        int bestRating = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (Driver candidate : candidates) {
            if (!candidate.isAvailable() || candidate.vehicleType() != vehicleType) {
                continue;
            }
            int distance = candidate.location().distanceMetresTo(pickup);
            if (distance > radiusMetres) {
                continue;
            }
            int rating = candidate.ratingHundredths();
            if (rating > bestRating || (rating == bestRating && distance < bestDistance)) {
                best = candidate;
                bestRating = rating;
                bestDistance = distance;
            }
        }
        return Optional.ofNullable(best);
    }
}
