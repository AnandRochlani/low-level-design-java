import java.util.List;

/**
 * One thing somebody paid for, and how it is divided.
 * The shares are computed once, at construction, and checked immediately.
 */
public class Expense {

    private final String id;
    private final String description;
    private final int totalInPaise;
    private final User paidBy;
    private final List<User> participants;
    private final SplitStrategy strategy;
    private final List<Split> shares;

    public Expense(String id,
                   String description,
                   int totalInPaise,
                   User paidBy,
                   List<User> participants,
                   SplitStrategy strategy) {
        if (totalInPaise <= 0) {
            throw new IllegalArgumentException("expense must be positive");
        }
        this.id = id;
        this.description = description;
        this.totalInPaise = totalInPaise;
        this.paidBy = paidBy;
        this.participants = List.copyOf(participants);
        this.strategy = strategy;
        this.shares = List.copyOf(strategy.split(totalInPaise, this.participants));

        int sum = 0;
        for (Split share : shares) {
            sum += share.amountInPaise();
        }
        if (sum != totalInPaise) {
            throw new IllegalStateException(
                    strategy.name() + " shares total " + Money.format(sum)
                            + " but the expense is " + Money.format(totalInPaise));
        }
    }

    public String id() {
        return id;
    }

    public String description() {
        return description;
    }

    public int totalInPaise() {
        return totalInPaise;
    }

    public User paidBy() {
        return paidBy;
    }

    public List<User> participants() {
        return participants;
    }

    public SplitStrategy strategy() {
        return strategy;
    }

    public List<Split> shares() {
        return shares;
    }
}
