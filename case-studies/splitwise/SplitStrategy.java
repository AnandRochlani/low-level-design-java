import java.util.List;

/**
 * How an expense total is divided among its participants.
 *
 * The axis of change: new ways to split money get added over time
 * (equal, exact, percent, shares, adjustment) without touching Expense.
 */
public interface SplitStrategy {

    String name();

    /**
     * Contract: the returned shares MUST sum to totalInPaise, and there
     * MUST be exactly one Split per participant, in participant order.
     */
    List<Split> split(int totalInPaise, List<User> participants);
}
