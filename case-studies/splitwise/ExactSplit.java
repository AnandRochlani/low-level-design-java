import java.util.ArrayList;
import java.util.List;

/** Caller states each participant's share in paise. They must add up to the total. */
public final class ExactSplit implements SplitStrategy {

    private final int[] amountsInPaise;

    public ExactSplit(int... amountsInPaise) {
        this.amountsInPaise = amountsInPaise.clone();
    }

    @Override
    public String name() {
        return "EXACT";
    }

    @Override
    public List<Split> split(int totalInPaise, List<User> participants) {
        if (amountsInPaise.length != participants.size()) {
            throw new IllegalArgumentException(
                    "expected " + participants.size() + " amounts, got " + amountsInPaise.length);
        }
        int sum = 0;
        for (int amount : amountsInPaise) {
            sum += amount;
        }
        if (sum != totalInPaise) {
            throw new IllegalArgumentException(
                    "exact shares total " + Money.format(sum)
                            + " but the expense is " + Money.format(totalInPaise));
        }

        List<Split> shares = new ArrayList<>();
        for (int i = 0; i < participants.size(); i++) {
            shares.add(new Split(participants.get(i), amountsInPaise[i]));
        }
        return shares;
    }
}
