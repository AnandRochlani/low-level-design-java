import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * The order lifecycle, written down ONCE, as data.
 *
 * Six rows. Every legal move is in the table; anything not in the table is
 * illegal by construction, and nobody has to remember to write an if.
 * Each row also records WHO may trigger it — because "the customer cannot mark
 * their own order paid" is a rule, not a comment.
 */
public enum OrderState {

    PLACED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    RETURNED;

    public record Transition(OrderState from, OrderState to, EnumSet<Trigger> allowed) {
    }

    private static final List<Transition> TABLE = List.of(
            new Transition(PLACED,    PAID,      EnumSet.of(Trigger.GATEWAY)),
            new Transition(PLACED,    CANCELLED, EnumSet.of(Trigger.CUSTOMER, Trigger.SYSTEM)),
            new Transition(PAID,      SHIPPED,   EnumSet.of(Trigger.WAREHOUSE)),
            new Transition(PAID,      CANCELLED, EnumSet.of(Trigger.CUSTOMER)),
            new Transition(SHIPPED,   DELIVERED, EnumSet.of(Trigger.COURIER)),
            new Transition(DELIVERED, RETURNED,  EnumSet.of(Trigger.CUSTOMER)));

    public static List<Transition> table() {
        return TABLE;
    }

    public boolean canMoveTo(OrderState next) {
        return TABLE.stream().anyMatch(row -> row.from() == this && row.to() == next);
    }

    /** Empty means terminal. Terminal is not a special case you wrote — it is an empty row. */
    public List<OrderState> nextStates() {
        List<OrderState> next = new ArrayList<>();
        for (Transition row : TABLE) {
            if (row.from() == this) {
                next.add(row.to());
            }
        }
        return next;
    }

    public boolean isTerminal() {
        return nextStates().isEmpty();
    }

    public EnumSet<Trigger> triggersFor(OrderState next) {
        for (Transition row : TABLE) {
            if (row.from() == this && row.to() == next) {
                return row.allowed();
            }
        }
        return EnumSet.noneOf(Trigger.class);
    }
}
