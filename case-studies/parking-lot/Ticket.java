import java.time.LocalDateTime;

/**
 * Has identity (the printed ticket id), so it is a class, not a record:
 * two tickets with the same fields are still two different tickets.
 */
public class Ticket {

    private final String id;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;
    private final String gate;

    public Ticket(String id, Vehicle vehicle, ParkingSpot spot, LocalDateTime entryTime, String gate) {
        this.id = id;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
        this.gate = gate;
    }

    public String id() {
        return id;
    }

    public Vehicle vehicle() {
        return vehicle;
    }

    public ParkingSpot spot() {
        return spot;
    }

    public LocalDateTime entryTime() {
        return entryTime;
    }

    public String gate() {
        return gate;
    }
}
