import java.util.List;
import java.util.Map;

/** Narrated demo: three split strategies, a balance sheet, and a simplified settlement. */
public class Main {

    public static void main(String[] args) {
        User anand = new User("u1", "Anand");
        User bhavna = new User("u2", "Bhavna");
        User chirag = new User("u3", "Chirag");
        User deepa = new User("u4", "Deepa");
        List<User> everyone = List.of(anand, bhavna, chirag, deepa);

        Group goa = new Group("Goa trip", everyone);
        System.out.println("=== Splitwise | group: " + goa.name() + " ===");
        System.out.println("members: Anand, Bhavna, Chirag, Deepa");
        System.out.println();

        Expense dinner = new Expense("e1", "Dinner", 400000, anand, everyone, new EqualSplit());
        goa.addExpense(dinner);
        printExpense("1. EQUAL split", dinner);

        Expense cab = new Expense("e2", "Cab", 120000, bhavna, everyone,
                new ExactSplit(30000, 20000, 40000, 30000));
        goa.addExpense(cab);
        printExpense("2. EXACT split", cab);

        Expense hotel = new Expense("e3", "Hotel", 900000, chirag, everyone,
                new PercentSplit(30, 30, 25, 15));
        goa.addExpense(hotel);
        printExpense("3. PERCENT split", hotel);

        // Not added to the group -- this exists only to prove the split adds up.
        // Expense's constructor throws if the shares do not sum to the total.
        System.out.println("== 4. rounding guard: Rs.100.00 EQUAL among 3 ==");
        Expense chai = new Expense("e4", "Chai", 10000, deepa,
                List.of(anand, bhavna, deepa), new EqualSplit());
        int sum = 0;
        for (Split share : chai.shares()) {
            System.out.println("  " + Money.pad(share.user().name(), 8)
                    + Money.format(share.amountInPaise()));
            sum += share.amountInPaise();
        }
        System.out.println("  shares total " + Money.format(sum) + " -> no paisa lost");
        System.out.println();

        BalanceSheet sheet = goa.balanceSheet();

        System.out.println("== 5. balance sheet: who owes whom ==");
        List<Transaction> pairwise = sheet.pairwiseSettlement();
        for (Transaction transaction : pairwise) {
            System.out.println("  " + transaction);
        }
        System.out.println("  -> " + pairwise.size() + " transactions, "
                + Money.format(BalanceSheet.totalMoved(pairwise)) + " moved");
        System.out.println();

        System.out.println("== 6. net position ==");
        Map<String, Integer> net = sheet.netBalances();
        for (User member : sheet.members()) {
            System.out.println("  " + Money.pad(member.name(), 8)
                    + Money.signed(net.get(member.id())));
        }
        System.out.println();

        System.out.println("== 7. simplified settlement ==");
        List<Transaction> simplified = sheet.simplify();
        for (Transaction transaction : simplified) {
            System.out.println("  " + transaction);
        }
        System.out.println("  -> " + simplified.size() + " transactions, "
                + Money.format(BalanceSheet.totalMoved(simplified)) + " moved");
        System.out.println();
        System.out.println("  " + pairwise.size() + " transactions -> "
                + simplified.size() + ", everyone ends in the same position");
    }

    private static void printExpense(String heading, Expense expense) {
        System.out.println("== " + heading + " ==");
        System.out.println("  " + expense.description() + "  "
                + Money.format(expense.totalInPaise())
                + "  paid by " + expense.paidBy().name()
                + "  [" + expense.strategy().name() + "]");
        for (Split share : expense.shares()) {
            System.out.println("  " + Money.pad(share.user().name(), 8)
                    + Money.format(share.amountInPaise()));
        }
        System.out.println();
    }
}
