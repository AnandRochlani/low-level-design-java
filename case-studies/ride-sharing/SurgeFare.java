/**
 * Surge is not a fare table. It is a multiplier wrapped around whatever the
 * fare table already says -- so it composes with any FareStrategy, including
 * a future one.
 *
 * The multiplier is basis points (18000 = 1.8x) so surge never introduces a
 * double into money arithmetic.
 */
public final class SurgeFare implements FareStrategy {

    private final FareStrategy base;
    private final int multiplierBasisPoints;

    public SurgeFare(FareStrategy base, int multiplierBasisPoints) {
        if (multiplierBasisPoints < 10000) {
            throw new IllegalArgumentException("surge cannot make a ride cheaper");
        }
        this.base = base;
        this.multiplierBasisPoints = multiplierBasisPoints;
    }

    public FareStrategy base() {
        return base;
    }

    public String multiplierText() {
        return multiplierBasisPoints / 10000 + "."
                + String.format("%02d", multiplierBasisPoints % 10000 / 100);
    }

    @Override
    public String name() {
        return base.name() + " x" + multiplierText() + " surge";
    }

    @Override
    public int fareInPaise(VehicleType vehicleType, int distanceMetres, int durationMinutes) {
        int baseFare = base.fareInPaise(vehicleType, distanceMetres, durationMinutes);
        return (int) ((long) baseFare * multiplierBasisPoints / 10000);
    }
}
