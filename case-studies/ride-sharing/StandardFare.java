import java.util.EnumMap;
import java.util.Map;

/** base + per-km + per-minute, with a floor. All integer paise. */
public final class StandardFare implements FareStrategy {

    private record RateCard(int baseInPaise, int perKmInPaise, int perMinuteInPaise,
                            int minimumInPaise) {
    }

    private static final Map<VehicleType, RateCard> RATES = new EnumMap<>(VehicleType.class);

    static {
        RATES.put(VehicleType.AUTO, new RateCard(2500, 1100, 100, 3000));
        RATES.put(VehicleType.MINI, new RateCard(4000, 1400, 150, 5000));
        RATES.put(VehicleType.SEDAN, new RateCard(6000, 1800, 200, 8000));
    }

    @Override
    public String name() {
        return "standard";
    }

    @Override
    public int fareInPaise(VehicleType vehicleType, int distanceMetres, int durationMinutes) {
        RateCard card = RATES.get(vehicleType);
        int distancePart = (int) ((long) card.perKmInPaise() * distanceMetres / 1000);
        int timePart = card.perMinuteInPaise() * durationMinutes;
        int total = card.baseInPaise() + distancePart + timePart;
        return Math.max(card.minimumInPaise(), total);
    }
}
