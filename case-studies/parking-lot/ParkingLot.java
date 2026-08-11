import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ParkingLot {

    private final String name;
    private final List<Floor> floors = new ArrayList<>();
    private final Map<String, Ticket> activeTickets = new LinkedHashMap<>();

    private SpotAllocationStrategy allocation;
    private PricingStrategy pricing;
    private int ticketSequence = 0;

    public ParkingLot(String name, SpotAllocationStrategy allocation, PricingStrategy pricing) {
        this.name = name;
        this.allocation = allocation;
        this.pricing = pricing;
    }

    public ParkingLot addFloor(Floor floor) {
        floors.add(floor);
        return this;
    }

    public void usePricing(PricingStrategy pricing) {
        this.pricing = pricing;
        System.out.println("  pricing switched to \"" + pricing.name() + "\"");
    }

    public void useAllocation(SpotAllocationStrategy allocation) {
        this.allocation = allocation;
    }

    public Optional<Ticket> park(Vehicle vehicle, LocalDateTime now, String gate) {
        Optional<ParkingSpot> found = allocation.allocate(floors, vehicle);
        if (found.isEmpty()) {
            System.out.println("  ! FULL - no free " + vehicle.fits() + " spot for " + vehicle);
            return Optional.empty();
        }
        ParkingSpot spot = found.get();
        spot.assign(vehicle);
        Ticket ticket = new Ticket(nextTicketId(), vehicle, spot, now, gate);
        activeTickets.put(ticket.id(), ticket);
        System.out.println("  " + ticket.id() + "  " + vehicle + " -> " + spot.id()
                + " (" + spot.type() + ")  via " + gate + "  at " + now.toLocalTime());
        return Optional.of(ticket);
    }

    public Receipt unpark(Ticket ticket, LocalDateTime exitTime) {
        activeTickets.remove(ticket.id());
        ticket.spot().release();
        long minutes = Duration.between(ticket.entryTime(), exitTime).toMinutes();
        Receipt receipt = new Receipt(ticket, minutes, pricing.feeInPaise(ticket, exitTime), pricing.name());
        System.out.println("  " + ticket.id() + "  " + ticket.vehicle() + " out of " + ticket.spot().id()
                + "  stayed " + minutes + " min  [" + receipt.pricingName() + "]  fee = " + receipt.feeLabel());
        return receipt;
    }

    public void printOccupancy() {
        for (Floor floor : floors) {
            System.out.println("  " + floor.occupancyLabel());
        }
        System.out.println("  open tickets: " + activeTickets.keySet());
    }

    public String name() {
        return name;
    }

    private String nextTicketId() {
        return String.format("T-%03d", ++ticketSequence);
    }
}
