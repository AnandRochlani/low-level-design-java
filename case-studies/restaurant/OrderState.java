/**
 * The order lifecycle, as types instead of flags.
 *
 * Four operations, and every one of them has a "depends when" answer -- which is
 * the same test we used on the vending machine. Sealed, so the compiler owns the
 * list of modes an order can be in.
 */
public sealed interface OrderState permits OpenState, ServingState, SettledState {

    String label();

    /** May the order still change shape at all? */
    boolean mutable();

    void addLine(Order order, MenuItem item, int qty, int seat);

    void fire(Order order, Course course);

    void comp(Order order, int lineId, String reason);

    void settle(Order order);
}

/** Seated, taking the order. Nothing has gone to the kitchen yet. */
final class OpenState implements OrderState {

    @Override public String label() { return "OPEN"; }
    @Override public boolean mutable() { return true; }

    @Override
    public void addLine(Order order, MenuItem item, int qty, int seat) {
        order.appendLine(item, qty, seat);
    }

    @Override
    public void fire(Order order, Course course) {
        order.sendToKitchen(course);
        order.moveTo(new ServingState());
    }

    @Override
    public void comp(Order order, int lineId, String reason) {
        throw new IllegalStateException(
                "cannot comp on order " + order.id() + ": nothing has been sent to the kitchen yet");
    }

    @Override
    public void settle(Order order) {
        throw new IllegalStateException(
                "cannot settle order " + order.id() + ": no course has been fired");
    }
}

/** Food is out. The order is alive: items still get added, comped, returned. */
final class ServingState implements OrderState {

    @Override public String label() { return "SERVING"; }
    @Override public boolean mutable() { return true; }

    @Override
    public void addLine(Order order, MenuItem item, int qty, int seat) {
        order.appendLine(item, qty, seat);           // the whole point of this lesson
    }

    @Override
    public void fire(Order order, Course course) {
        order.sendToKitchen(course);
    }

    @Override
    public void comp(Order order, int lineId, String reason) {
        order.applyComp(lineId, reason);
    }

    @Override
    public void settle(Order order) {
        order.moveTo(new SettledState());
    }
}

/** Paid and closed. The order is now history, and history does not change. */
final class SettledState implements OrderState {

    @Override public String label() { return "SETTLED"; }
    @Override public boolean mutable() { return false; }

    @Override
    public void addLine(Order order, MenuItem item, int qty, int seat) {
        throw new IllegalStateException(
                "cannot add " + item.describe() + " to order " + order.id() + ": it is SETTLED");
    }

    @Override
    public void fire(Order order, Course course) {
        throw new IllegalStateException(
                "cannot fire " + course + " on order " + order.id() + ": it is SETTLED");
    }

    @Override
    public void comp(Order order, int lineId, String reason) {
        throw new IllegalStateException(
                "cannot comp line #" + lineId + " on order " + order.id()
                        + ": it is SETTLED -- reverse the payment instead");
    }

    @Override
    public void settle(Order order) {
        throw new IllegalStateException("order " + order.id() + " is already SETTLED");
    }
}
