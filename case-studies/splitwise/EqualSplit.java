import java.util.ArrayList;
import java.util.List;

/** Divide the total evenly. The leftover paise go to the first participants. */
public final class EqualSplit implements SplitStrategy {

    @Override
    public String name() {
        return "EQUAL";
    }

    @Override
    public List<Split> split(int totalInPaise, List<User> participants) {
        int n = participants.size();
        int base = totalInPaise / n;
        int remainder = totalInPaise % n;

        List<Split> shares = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int extra = (i < remainder) ? 1 : 0;
            shares.add(new Split(participants.get(i), base + extra));
        }
        return shares;
    }
}
