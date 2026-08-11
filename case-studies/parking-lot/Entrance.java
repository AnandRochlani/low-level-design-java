import java.time.LocalDateTime;
import java.util.Optional;

public class Entrance {

    private final String name;
    private final ParkingLot lot;

    public Entrance(String name, ParkingLot lot) {
        this.name = name;
        this.lot = lot;
    }

    public Optional<Ticket> pressButton(Vehicle vehicle, LocalDateTime now) {
        return lot.park(vehicle, now, name);
    }

    public String name() {
        return name;
    }
}
