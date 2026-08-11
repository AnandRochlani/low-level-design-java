/**
 * The one state machine that spans all three sides of the marketplace.
 *
 * Six of these are reached on the happy path or by a party's decision; the
 * three terminal failures are named separately on purpose, because "why did
 * this order die" is a business question, not an implementation detail.
 */
public enum OrderStatus {

    PLACED,        // customer paid; nobody has agreed to anything yet
    ACCEPTED,      // gate 1 passed: the restaurant is cooking
    ASSIGNED,      // gate 2 passed: a partner is riding to the restaurant
    PICKED_UP,     // food is on the bike
    DELIVERED,     // happy ending

    REJECTED,      // gate 1 failed: restaurant said no
    UNFULFILLED,   // gate 2 failed: nobody could carry it
    CANCELLED;     // the customer pulled out

    public boolean isTerminal() {
        return this == DELIVERED || this == REJECTED || this == UNFULFILLED || this == CANCELLED;
    }
}
