import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Who owes whom. Keyed by user id, values in paise.
 * ledger.get(a).get(b) = what a owes b, before netting.
 */
public class BalanceSheet {

    private final Map<String, User> people = new LinkedHashMap<>();
    private final Map<String, Map<String, Integer>> ledger = new LinkedHashMap<>();

    public BalanceSheet(List<User> members) {
        for (User member : members) {
            people.put(member.id(), member);
        }
    }

    /** debtor now owes creditor an extra amount. Paying for yourself is not a debt. */
    public void record(User debtor, User creditor, int amountInPaise) {
        if (debtor.equals(creditor) || amountInPaise == 0) {
            return;
        }
        people.putIfAbsent(debtor.id(), debtor);
        people.putIfAbsent(creditor.id(), creditor);
        ledger.computeIfAbsent(debtor.id(), k -> new LinkedHashMap<>())
                .merge(creditor.id(), amountInPaise, Integer::sum);
    }

    private int owed(String debtorId, String creditorId) {
        return ledger.getOrDefault(debtorId, Map.of()).getOrDefault(creditorId, 0);
    }

    /** One netted transaction per pair that still has a non-zero balance. */
    public List<Transaction> pairwiseSettlement() {
        List<User> members = new ArrayList<>(people.values());
        List<Transaction> result = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            for (int j = i + 1; j < members.size(); j++) {
                User a = members.get(i);
                User b = members.get(j);
                int net = owed(a.id(), b.id()) - owed(b.id(), a.id());
                if (net > 0) {
                    result.add(new Transaction(a, b, net));
                } else if (net < 0) {
                    result.add(new Transaction(b, a, -net));
                }
            }
        }
        return result;
    }

    /** Positive = the group owes this person. Negative = this person owes the group. */
    public Map<String, Integer> netBalances() {
        Map<String, Integer> net = new LinkedHashMap<>();
        for (String id : people.keySet()) {
            net.put(id, 0);
        }
        for (Map.Entry<String, Map<String, Integer>> row : ledger.entrySet()) {
            for (Map.Entry<String, Integer> cell : row.getValue().entrySet()) {
                net.merge(row.getKey(), -cell.getValue(), Integer::sum);
                net.merge(cell.getKey(), cell.getValue(), Integer::sum);
            }
        }
        return net;
    }

    /**
     * Minimum-cash-flow settlement: repeatedly make the biggest debtor pay the
     * biggest creditor. Greedy, not provably optimal, but it removes every
     * person whose net position is already zero and never needs more than n-1
     * transactions.
     */
    public List<Transaction> simplify() {
        Map<String, Integer> net = netBalances();
        List<Transaction> result = new ArrayList<>();

        while (true) {
            String creditorId = null;
            String debtorId = null;
            int maxCredit = 0;
            int maxDebit = 0;
            for (Map.Entry<String, Integer> entry : net.entrySet()) {
                if (entry.getValue() > maxCredit) {
                    maxCredit = entry.getValue();
                    creditorId = entry.getKey();
                }
                if (entry.getValue() < maxDebit) {
                    maxDebit = entry.getValue();
                    debtorId = entry.getKey();
                }
            }
            if (creditorId == null || debtorId == null) {
                break;
            }
            int amount = Math.min(maxCredit, -maxDebit);
            result.add(new Transaction(people.get(debtorId), people.get(creditorId), amount));
            net.put(creditorId, maxCredit - amount);
            net.put(debtorId, maxDebit + amount);
        }
        return result;
    }

    public User person(String id) {
        return people.get(id);
    }

    public List<User> members() {
        return new ArrayList<>(people.values());
    }

    public static int totalMoved(List<Transaction> transactions) {
        int total = 0;
        for (Transaction transaction : transactions) {
            total += transaction.amountInPaise();
        }
        return total;
    }
}
