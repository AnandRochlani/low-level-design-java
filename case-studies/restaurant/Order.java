import java.util.ArrayList;
import java.util.List;

/**
 * The living object at the centre of this system.
 *
 * A booking is created once and then it is basically read-only. An order is
 * created almost empty and keeps changing for the next ninety minutes: lines
 * arrive in courses, some come back, some get comped. It carries NO total --
 * ask Bill.of(order) for that, and ask it again after anything changes.
 */
public final class Order {

    private final String id;
    private final String tableId;
    private final int partySize;

    private final List<OrderLine> lines = new ArrayList<>();
    private final List<OrderListener> listeners = new ArrayList<>();

    private OrderState state = new OpenState();
    private int nextLineId = 1;
    private int ticketSeq = 0;

    Order(String id, String tableId, int partySize) {
        this.id = id;
        this.tableId = tableId;
        this.partySize = partySize;
    }

    public String id() { return id; }
    public String tableId() { return tableId; }
    public int partySize() { return partySize; }
    public String state() { return state.label(); }

    /** Unmodifiable view: nobody edits the order by editing this list. */
    public List<OrderLine> lines() { return List.copyOf(lines); }

    public void subscribe(OrderListener listener) { listeners.add(listener); }

    /* ---- the four operations, each delegating to the current state ---- */

    public void addLine(MenuItem item, int qty, int seat) {
        state.addLine(this, item, qty, seat);
    }

    public void fire(Course course) {
        state.fire(this, course);
    }

    public void comp(int lineId, String reason) {
        state.comp(this, lineId, reason);
    }

    public void settle() {
        state.settle(this);
    }

    /** Not a state operation: legal whenever the order is still mutable. */
    public void serve(Course course) {
        if (!state.mutable()) {
            throw new IllegalStateException("cannot serve " + course + " on a " + state.label() + " order");
        }
        for (OrderLine line : lines) {
            if (line.item().course() == course && line.state() == LineState.FIRED) {
                line.markServed();
            }
        }
    }

    public void giveBack(int lineId, String reason) {
        if (!state.mutable()) {
            throw new IllegalStateException("cannot return line #" + lineId + " on a " + state.label() + " order");
        }
        find(lineId).giveBack(reason);
    }

    /* ---- package-private: the states drive these, nobody else ---- */

    void moveTo(OrderState next) { this.state = next; }

    void appendLine(MenuItem item, int qty, int seat) {
        if (seat < 1 || seat > partySize) {
            throw new IllegalArgumentException("seat " + seat + " is not in a party of " + partySize);
        }
        lines.add(new OrderLine(nextLineId++, item, qty, seat));
    }

    void applyComp(int lineId, String reason) {
        find(lineId).comp(reason);
    }

    void sendToKitchen(Course course) {
        List<OrderLine> batch = new ArrayList<>();
        for (OrderLine line : lines) {
            if (line.item().course() == course && line.state() == LineState.PLACED) {
                line.markFired();
                batch.add(line);
            }
        }
        if (batch.isEmpty()) {
            throw new IllegalStateException("nothing to fire for " + course + " on order " + id);
        }
        KitchenTicket ticket = new KitchenTicket(++ticketSeq, id, tableId, course, List.copyOf(batch));
        for (OrderListener listener : listeners) {
            listener.courseFired(ticket);
        }
    }

    private OrderLine find(int lineId) {
        for (OrderLine line : lines) {
            if (line.id() == lineId) return line;
        }
        throw new IllegalArgumentException("no line #" + lineId + " on order " + id);
    }

    @Override
    public String toString() {
        return id + " table=" + tableId + " party=" + partySize
                + " state=" + state.label() + " lines=" + lines.size();
    }
}
