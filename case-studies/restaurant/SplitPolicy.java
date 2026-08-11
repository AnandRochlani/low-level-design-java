import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Strategy. How one bill becomes several payments.
 *
 * Every implementation has exactly one hard obligation: the shares must add up
 * to the bill total, to the paise. That is what makes the rounding rule part of
 * the design instead of a rounding accident.
 */
public interface SplitPolicy {

    String name();

    List<Share> split(Order order, Bill bill);

    /** One payer's slice of a bill. */
    record Share(String payer, int amountPaise, String basis) { }

    static int sum(List<Share> shares) {
        int total = 0;
        for (Share s : shares) total += s.amountPaise();
        return total;
    }
}

/** n ways, and somebody has to absorb the leftover paise. Say who, out loud. */
final class EqualSplit implements SplitPolicy {

    private final List<String> payers;

    EqualSplit(List<String> payers) { this.payers = List.copyOf(payers); }

    @Override public String name() { return "equal/" + payers.size(); }

    @Override
    public List<Share> split(Order order, Bill bill) {
        int n = payers.size();
        int each = bill.totalPaise() / n;
        int leftover = bill.totalPaise() - each * n;      // 0..n-1 paise
        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int amount = each + (i == 0 ? leftover : 0);
            shares.add(new Share(payers.get(i), amount,
                    i == 0 && leftover > 0 ? "1/" + n + " + " + leftover + "p rounding" : "1/" + n));
        }
        return shares;
    }
}

/**
 * Itemized: you pay for what you ate. Only possible because every OrderLine
 * carries a seat number -- which is a decision made back in the class diagram,
 * long before anyone asked for split bills.
 *
 * Service charge and tax are apportioned in proportion to each payer's food,
 * and the largest payer absorbs the rounding remainder.
 */
final class BySeatSplit implements SplitPolicy {

    private final Map<Integer, String> seatToPayer;

    BySeatSplit(Map<Integer, String> seatToPayer) {
        this.seatToPayer = new LinkedHashMap<>(seatToPayer);
    }

    @Override public String name() { return "itemized/by-seat"; }

    @Override
    public List<Share> split(Order order, Bill bill) {
        Map<String, Integer> food = new LinkedHashMap<>();
        for (String payer : seatToPayer.values()) food.putIfAbsent(payer, 0);

        for (OrderLine line : order.lines()) {
            String payer = seatToPayer.get(line.seat());
            if (payer == null) {
                throw new IllegalStateException("seat " + line.seat() + " is not assigned to a payer");
            }
            food.merge(payer, line.chargeablePaise(), Integer::sum);
        }

        int subtotal = bill.subtotalPaise();
        List<Share> shares = new ArrayList<>();
        int allocated = 0;
        String biggest = null;
        int biggestFood = -1;

        for (Map.Entry<String, Integer> e : food.entrySet()) {
            int mine = e.getValue();
            int amount = subtotal == 0 ? 0
                    : (int) ((bill.totalPaise() * (long) mine) / subtotal);   // floor
            allocated += amount;
            shares.add(new Share(e.getKey(), amount, "food " + Bill.rupees(mine) + " + share of tax"));
            if (mine > biggestFood) { biggestFood = mine; biggest = e.getKey(); }
        }

        int leftover = bill.totalPaise() - allocated;
        if (leftover != 0) {
            for (int i = 0; i < shares.size(); i++) {
                Share s = shares.get(i);
                if (s.payer().equals(biggest)) {
                    shares.set(i, new Share(s.payer(), s.amountPaise() + leftover,
                            s.basis() + " + " + leftover + "p rounding"));
                    break;
                }
            }
        }
        return shares;
    }
}
