import java.util.ArrayList;
import java.util.List;

public class Floor {

    private final int number;
    private final List<ParkingSpot> spots = new ArrayList<>();

    public Floor(int number) {
        this.number = number;
    }

    public Floor addSpots(SpotType type, int count) {
        long existing = spots.stream().filter(s -> s.type() == type).count();
        for (int i = 1; i <= count; i++) {
            spots.add(new ParkingSpot("F" + number + "-" + type.code() + (existing + i), number, type));
        }
        return this;
    }

    public int number() {
        return number;
    }

    public List<ParkingSpot> spots() {
        return spots;
    }

    public String occupancyLabel() {
        StringBuilder sb = new StringBuilder("F" + number);
        for (SpotType type : SpotType.values()) {
            long total = spots.stream().filter(s -> s.type() == type).count();
            if (total == 0) {
                continue;
            }
            long used = spots.stream().filter(s -> s.type() == type && !s.isFree()).count();
            sb.append("  ").append(type.code()).append(' ').append(used).append('/').append(total);
        }
        return sb.toString();
    }
}
