import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The order is the only object all three sides share, so it is the only object
 * allowed to decide what may happen next.
 *
 * The transition table below answers TWO questions in one place:
 *   1. is this move legal from where we are?      (the state machine)
 *   2. is THIS party allowed to make it?          (the ownership rule)
 *
 * Question 2 is the one that separates a food-delivery answer from a
 * vending-machine answer. A vending machine has one actor. This has four.
 */
public final class Order {

    /** The three sides of the marketplace -- plus the referee that runs it. */
    public enum Party {
        CUSTOMER, RESTAURANT, PARTNER, PLATFORM
    }

    /** One line of the basket. */
    public record Line(MenuItem item, int qty) {
        public int amountInPaise() {
            return item.priceInPaise() * qty;
        }
    }

    /**
     * from -> (to -> the ONLY party who may trigger it).
     * Read a row out loud and you have said the business rule.
     *
     * EnumMap, not Map.of: an immutable Map randomises its iteration order per
     * JVM, and this map's key set is printed in error messages. Deterministic
     * output beats a one-line literal.
     */
    private static final Map<OrderStatus, Map<OrderStatus, Party>> LEGAL = new EnumMap<>(OrderStatus.class);

    static {
        LEGAL.put(OrderStatus.PLACED, row(
                OrderStatus.ACCEPTED, Party.RESTAURANT,
                OrderStatus.REJECTED, Party.RESTAURANT,
                OrderStatus.CANCELLED, Party.CUSTOMER));
        LEGAL.put(OrderStatus.ACCEPTED, row(
                OrderStatus.ASSIGNED, Party.PLATFORM,
                OrderStatus.UNFULFILLED, Party.PLATFORM,
                OrderStatus.CANCELLED, Party.CUSTOMER));
        LEGAL.put(OrderStatus.ASSIGNED, row(
                OrderStatus.PICKED_UP, Party.PARTNER,
                OrderStatus.CANCELLED, Party.CUSTOMER));
        LEGAL.put(OrderStatus.PICKED_UP, row(
                OrderStatus.DELIVERED, Party.PARTNER));
    }

    private static Map<OrderStatus, Party> row(Object... pairs) {
        Map<OrderStatus, Party> row = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            row.put((OrderStatus) pairs[i], (Party) pairs[i + 1]);
        }
        return row;
    }

    private final String id;
    private final Customer customer;
    private final Restaurant restaurant;
    private final List<Line> lines;
    private final int placedAtMinute;
    private final List<String> history = new ArrayList<>();

    private OrderStatus status = OrderStatus.PLACED;
    private DeliveryPartner partner;
    private int etaMinutes;

    public Order(String id, Customer customer, Restaurant restaurant, List<Line> lines, int placedAtMinute) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("an order with no items is not an order");
        }
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.lines = List.copyOf(lines);
        this.placedAtMinute = placedAtMinute;
        history.add(Money.clock(placedAtMinute) + "  PLACED by CUSTOMER");
    }

    /**
     * The single door. Every status change in the system goes through here,
     * whichever side of the marketplace pushed the button.
     */
    public void moveTo(OrderStatus target, Party by, int minute) {
        if (status.isTerminal()) {
            throw new IllegalStateException(id + " is already " + status + " -- nothing more can happen to it");
        }
        Map<OrderStatus, Party> allowed = LEGAL.get(status);
        Party owner = allowed.get(target);
        if (owner == null) {
            throw new IllegalStateException(id + ": " + status + " -> " + target
                    + " is not a legal move (legal here: " + allowed.keySet() + ")");
        }
        if (owner != by) {
            throw new IllegalStateException(id + ": " + by + " may not move " + status + " -> " + target
                    + " -- that transition belongs to " + owner);
        }
        status = target;
        history.add(Money.clock(minute) + "  " + target + " by " + by);
    }

    public String id() {
        return id;
    }

    public OrderStatus status() {
        return status;
    }

    public Customer customer() {
        return customer;
    }

    public Restaurant restaurant() {
        return restaurant;
    }

    public List<Line> lines() {
        return lines;
    }

    public int placedAtMinute() {
        return placedAtMinute;
    }

    public DeliveryPartner partner() {
        return partner;
    }

    void setPartner(DeliveryPartner partner) {
        this.partner = partner;
    }

    public int etaMinutes() {
        return etaMinutes;
    }

    void setEtaMinutes(int etaMinutes) {
        this.etaMinutes = etaMinutes;
    }

    public int totalInPaise() {
        int total = 0;
        for (Line line : lines) {
            total += line.amountInPaise();
        }
        return total;
    }

    /**
     * The refund rule lives on the order because it depends only on the order's
     * own state: before the kitchen starts, cancelling is free.
     */
    public int cancellationFeeInPaise() {
        return switch (status) {
            case PLACED -> 0;
            case ACCEPTED, ASSIGNED -> totalInPaise() * 30 / 100;
            default -> 0;
        };
    }

    public List<String> history() {
        return List.copyOf(history);
    }

    public String basket() {
        StringBuilder b = new StringBuilder();
        for (Line line : lines) {
            if (b.length() > 0) {
                b.append(", ");
            }
            b.append(line.qty()).append("x ").append(line.item().name());
        }
        return b.toString();
    }
}
