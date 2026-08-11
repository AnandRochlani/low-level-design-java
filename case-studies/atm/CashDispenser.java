import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Holds notes and works out a note breakdown, largest note first (greedy).
 *
 * planFor() decides. dispense() acts. Keeping those two apart is what lets a
 * transaction check "can I pay this out?" BEFORE it debits anybody's account.
 */
public class CashDispenser {

    /** Rupee denominations, always high to low - greedy depends on the order. */
    private static final int[] DENOMINATIONS = { 2000, 500, 200, 100 };
    public static final int SMALLEST_NOTE = 100;

    private final Map<Integer, Integer> notes = new LinkedHashMap<>();

    public CashDispenser() {
        for (int denomination : DENOMINATIONS) {
            notes.put(denomination, 0);
        }
    }

    public void load(int denomination, int count) {
        notes.merge(denomination, count, Integer::sum);
    }

    /**
     * Empty means "this machine cannot pay this amount out" - either the amount
     * is not a multiple of the smallest note, or the notes on hand do not add up.
     */
    public Optional<Map<Integer, Integer>> planFor(int amountInPaise) {
        if (amountInPaise <= 0 || amountInPaise % Money.paise(SMALLEST_NOTE) != 0) {
            return Optional.empty();
        }
        int remaining = amountInPaise / 100;
        Map<Integer, Integer> plan = new LinkedHashMap<>();
        for (int denomination : DENOMINATIONS) {
            int wanted = remaining / denomination;
            int take = Math.min(wanted, notes.get(denomination));
            if (take > 0) {
                plan.put(denomination, take);
                remaining -= take * denomination;
            }
        }
        return remaining == 0 ? Optional.of(plan) : Optional.empty();
    }

    /** Only ever called with a plan that planFor() just produced. */
    public void dispense(Map<Integer, Integer> plan) {
        plan.forEach((denomination, count) -> notes.merge(denomination, -count, Integer::sum));
    }

    public static String describe(Map<Integer, Integer> plan) {
        StringBuilder text = new StringBuilder();
        plan.forEach((denomination, count) -> {
            if (text.length() > 0) {
                text.append(" + ");
            }
            text.append(count).append(" x Rs.").append(denomination);
        });
        return text.toString();
    }

    public String cashOnHand() {
        StringBuilder text = new StringBuilder();
        int total = 0;
        for (int denomination : DENOMINATIONS) {
            int count = notes.get(denomination);
            total += denomination * count;
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(denomination).append("x").append(count);
        }
        return text + " = " + Money.rupees(Money.paise(total));
    }
}
