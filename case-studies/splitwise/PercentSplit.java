import java.util.ArrayList;
import java.util.List;

/**
 * Caller states each participant's percentage. Percentages must add to 100.
 * The last participant absorbs the rounding remainder, so the shares always
 * sum back to the exact total.
 */
public final class PercentSplit implements SplitStrategy {

    private final int[] percents;

    public PercentSplit(int... percents) {
        this.percents = percents.clone();
    }

    @Override
    public String name() {
        return "PERCENT";
    }

    public int percentFor(int index) {
        return percents[index];
    }

    @Override
    public List<Split> split(int totalInPaise, List<User> participants) {
        if (percents.length != participants.size()) {
            throw new IllegalArgumentException(
                    "expected " + participants.size() + " percentages, got " + percents.length);
        }
        int sum = 0;
        for (int percent : percents) {
            sum += percent;
        }
        if (sum != 100) {
            throw new IllegalArgumentException("percentages add to " + sum + ", not 100");
        }

        List<Split> shares = new ArrayList<>();
        int allocated = 0;
        for (int i = 0; i < participants.size() - 1; i++) {
            int share = (int) ((long) totalInPaise * percents[i] / 100);
            allocated += share;
            shares.add(new Split(participants.get(i), share));
        }
        int last = participants.size() - 1;
        shares.add(new Split(participants.get(last), totalInPaise - allocated));
        return shares;
    }
}
