import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The platform. It does NOT own the state machine -- Order does. It owns the
 * choreography: who is asked what, in what order, and what side effects a
 * successful transition drags along with it.
 *
 * Every public method here is one real-world event.
 */
public final class FoodDeliveryService {

    private static final int MINUTES_PER_KM = 3;

    private final List<Restaurant> restaurants = new ArrayList<>();
    private final List<DeliveryPartner> partners = new ArrayList<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private PartnerAssignment assignment;
    private int nextOrderNumber = 1;

    public FoodDeliveryService(PartnerAssignment assignment) {
        this.assignment = assignment;
    }

    public void register(Restaurant r) {
        restaurants.add(r);
    }

    public void register(DeliveryPartner p) {
        partners.add(p);
    }

    /** Swappable at runtime -- the whole point of the Strategy. */
    public void useAssignment(PartnerAssignment assignment) {
        this.assignment = assignment;
    }

    public String assignmentName() {
        return assignment.name();
    }

    public List<DeliveryPartner> partners() {
        return List.copyOf(partners);
    }

    // ---------- browse ----------

    public List<Restaurant> browse(Location where, int radiusKm) {
        List<Restaurant> near = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isOpen() && r.location().kmTo(where) <= radiusKm) {
                near.add(r);
            }
        }
        return near;
    }

    // ---------- the customer's event ----------

    public Order placeOrder(Customer customer, Restaurant restaurant, List<Order.Line> lines, int minute) {
        String id = String.format("ORD-%03d", nextOrderNumber++);
        Order order = new Order(id, customer, restaurant, lines, minute);
        orders.put(id, order);
        return order;
    }

    // ---------- gate 1: the restaurant's event ----------

    public boolean restaurantDecides(Order order, int minute) {
        Restaurant r = order.restaurant();
        if (!r.canAccept()) {
            order.moveTo(OrderStatus.REJECTED, Order.Party.RESTAURANT, minute);
            return false;
        }
        order.moveTo(OrderStatus.ACCEPTED, Order.Party.RESTAURANT, minute);
        r.startCooking();
        return true;
    }

    // ---------- gate 2: the platform's event ----------

    public Optional<DeliveryPartner> assignPartner(Order order, int minute) {
        Optional<DeliveryPartner> chosen = assignment.pick(partners, order);
        if (chosen.isEmpty()) {
            order.moveTo(OrderStatus.UNFULFILLED, Order.Party.PLATFORM, minute);
            order.restaurant().stopCooking();
            return Optional.empty();
        }
        DeliveryPartner p = chosen.get();
        order.moveTo(OrderStatus.ASSIGNED, Order.Party.PLATFORM, minute);
        p.take(order.id());
        order.setPartner(p);
        order.setEtaMinutes(eta(order, p, minute));
        return chosen;
    }

    // ---------- the partner's events ----------

    public void pickUp(Order order, int minute) {
        order.moveTo(OrderStatus.PICKED_UP, Order.Party.PARTNER, minute);
        order.restaurant().stopCooking();
    }

    public void deliver(Order order, int minute) {
        order.moveTo(OrderStatus.DELIVERED, Order.Party.PARTNER, minute);
        order.partner().release(order.customer().address());
    }

    // ---------- the customer's other event ----------

    /** What the customer is told. Read the fee BEFORE the move -- afterwards the state is CANCELLED. */
    public record Cancellation(int feeInPaise, int refundInPaise) {
    }

    public Cancellation cancel(Order order, int minute) {
        boolean kitchenBusy = order.status() == OrderStatus.ACCEPTED || order.status() == OrderStatus.ASSIGNED;
        DeliveryPartner assigned = order.partner();
        int fee = order.cancellationFeeInPaise();
        order.moveTo(OrderStatus.CANCELLED, Order.Party.CUSTOMER, minute);
        if (kitchenBusy) {
            order.restaurant().stopCooking();
        }
        if (assigned != null) {
            assigned.release(assigned.location());
        }
        return new Cancellation(fee, order.totalInPaise() - fee);
    }

    // ---------- ETA ----------

    private int eta(Order order, DeliveryPartner p, int minute) {
        int toKitchen = p.location().kmTo(order.restaurant().location()) * MINUTES_PER_KM;
        int toDoor = order.restaurant().location().kmTo(order.customer().address()) * MINUTES_PER_KM;
        int cookingLeft = Math.max(0, order.restaurant().prepMinutes() - (minute - order.placedAtMinute()));
        return Math.max(toKitchen, cookingLeft) + toDoor;
    }
}
