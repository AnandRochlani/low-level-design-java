/**
 * How a completed trip turns into money.
 *
 * The axis of change: pricing rules change constantly (city, promo, surge,
 * airport levy) while a Trip stays exactly what it is.
 */
public interface FareStrategy {

    String name();

    int fareInPaise(VehicleType vehicleType, int distanceMetres, int durationMinutes);
}
