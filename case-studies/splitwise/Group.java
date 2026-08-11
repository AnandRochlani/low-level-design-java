import java.util.ArrayList;
import java.util.List;

/** A set of people plus the expenses they share. Owns one balance sheet. */
public class Group {

    private final String name;
    private final List<User> members;
    private final List<Expense> expenses = new ArrayList<>();
    private final BalanceSheet balanceSheet;

    public Group(String name, List<User> members) {
        this.name = name;
        this.members = List.copyOf(members);
        this.balanceSheet = new BalanceSheet(this.members);
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        for (Split share : expense.shares()) {
            balanceSheet.record(share.user(), expense.paidBy(), share.amountInPaise());
        }
    }

    public String name() {
        return name;
    }

    public List<User> members() {
        return members;
    }

    public List<Expense> expenses() {
        return List.copyOf(expenses);
    }

    public BalanceSheet balanceSheet() {
        return balanceSheet;
    }
}
