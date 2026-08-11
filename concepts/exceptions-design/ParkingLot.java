import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ParkingLot {

    private final int capacity;
    private final Set<String> permittedSizes;
    private final Map<String, Ticket> issued = new LinkedHashMap<>();
    private int nextSlot = 1;
    private int counter = 0;

    public ParkingLot(int capacity) {
        this(capacity, Set.of("SMALL", "LARGE"));
    }

    public ParkingLot(int capacity, Set<String> permittedSizes) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive: " + capacity);
        }
        if (permittedSizes.isEmpty()) {
            throw new IllegalArgumentException("a lot must accept at least one size");
        }
        this.capacity = capacity;
        this.permittedSizes = Set.copyOf(permittedSizes);
    }

    /** The signature says it: this can fail, and here is the family of failures. */
    public Ticket park(Vehicle vehicle) throws ParkingException {
        if (!permittedSizes.contains(vehicle.size())) {
            throw new OversizeVehicleException(vehicle.size(), permittedSizes);
        }
        if (issued.size() >= capacity) {
            throw new LotFullException(vehicle.size(), capacity);
        }
        Ticket ticket = new Ticket("T-" + (++counter), vehicle, nextSlot++);
        issued.put(ticket.id(), ticket);
        return ticket;
    }

    /** Absent is normal -> Optional, no exception. */
    public Optional<Ticket> findTicket(String id) {
        return Optional.ofNullable(issued.get(id));
    }

    /** Absent means the caller is broken -> unchecked, no catch block forced. */
    public Ticket requireTicket(String id) {
        Ticket ticket = issued.get(id);
        if (ticket == null) {
            throw new UnknownTicketException(id);
        }
        return ticket;
    }

    public int occupied() {
        return issued.size();
    }

    public int capacity() {
        return capacity;
    }
}
