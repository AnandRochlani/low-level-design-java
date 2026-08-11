import java.util.ArrayList;
import java.util.List;

/**
 * An order is immutable in everything that matters (its lines, its total) and
 * mutable in exactly one thing: its state.
 *
 * moveTo() is package-private. Only ShopService may walk the machine, because
 * every move is really two moves — the order changes AND stock or money changes
 * with it. Let anyone call moveTo() and those two drift apart silently.
 */
public final class Order {

    private final String id;
    private final String customerId;
    private final String shippingAddress;
    private final List<OrderLine> lines;
    private final String reservationId;
    private final List<String> history = new ArrayList<>();
    private OrderState state;

    Order(String id, String customerId, String shippingAddress, List<OrderLine> lines, String reservationId) {
        this.id = id;
        this.customerId = customerId;
        this.shippingAddress = shippingAddress;
        this.lines = List.copyOf(lines);
        this.reservationId = reservationId;
        this.state = OrderState.PLACED;
        this.history.add("PLACED");
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public String shippingAddress() {
        return shippingAddress;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public String reservationId() {
        return reservationId;
    }

    public OrderState state() {
        return state;
    }

    public List<String> history() {
        return history;
    }

    /** Computed from the frozen lines. Nothing here can reach the live catalog. */
    public int totalInPaise() {
        int total = 0;
        for (OrderLine line : lines) {
            total += line.lineTotalInPaise();
        }
        return total;
    }

    void moveTo(OrderState next, Trigger by) {
        if (!state.canMoveTo(next)) {
            throw new IllegalStateException(
                    id + ": " + state + " -> " + next + " is not a legal transition"
                            + " (legal from " + state + ": " + state.nextStates() + ")");
        }
        if (!state.triggersFor(next).contains(by)) {
            throw new IllegalStateException(
                    id + ": " + state + " -> " + next + " may be triggered by "
                            + state.triggersFor(next) + ", not by " + by);
        }
        this.state = next;
        this.history.add(next + " by " + by);
    }
}
