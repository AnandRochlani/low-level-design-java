import java.time.LocalDateTime;

public class ExitGate {

    private final String name;
    private final ParkingLot lot;

    public ExitGate(String name, ParkingLot lot) {
        this.name = name;
        this.lot = lot;
    }

    public Receipt scan(Ticket ticket, LocalDateTime now) {
        return lot.unpark(ticket, now);
    }

    public String name() {
        return name;
    }
}
