import java.util.Map;
import java.util.Optional;

/**
 * What the customer asked for. Sealed, because the set of things an ATM can do
 * is fixed by the bank, not by whoever imports this package.
 */
public sealed interface Transaction permits Withdraw, Deposit, BalanceEnquiry {

    record Result(boolean ok, String message) {

        static Result ok(String message) {
            return new Result(true, message);
        }

        static Result fail(String message) {
            return new Result(false, message);
        }
    }

    String label();

    Result execute(ATM atm, Account account);
}

/** Check everything first. Move money last. That ordering is the whole lesson. */
record Withdraw(int amountInPaise) implements Transaction {

    public String label() {
        return "WITHDRAW " + Money.rupees(amountInPaise);
    }

    public Result execute(ATM atm, Account account) {
        if (amountInPaise <= 0 || amountInPaise % Money.paise(CashDispenser.SMALLEST_NOTE) != 0) {
            return Result.fail("amount must be a positive multiple of Rs."
                    + CashDispenser.SMALLEST_NOTE);
        }
        if (!account.canDebit(amountInPaise)) {
            return Result.fail("insufficient balance | you have " + account.balanceLabel());
        }
        Optional<Map<Integer, Integer>> plan = atm.dispenser().planFor(amountInPaise);
        if (plan.isEmpty()) {
            return Result.fail("this machine cannot dispense " + Money.rupees(amountInPaise)
                    + " | notes on hand: " + atm.dispenser().cashOnHand());
        }
        account.debit(amountInPaise);
        atm.dispenser().dispense(plan.get());
        return Result.ok("dispensed " + Money.rupees(amountInPaise)
                + " as " + CashDispenser.describe(plan.get())
                + " | balance = " + account.balanceLabel());
    }
}

record Deposit(int amountInPaise) implements Transaction {

    public String label() {
        return "DEPOSIT " + Money.rupees(amountInPaise);
    }

    public Result execute(ATM atm, Account account) {
        if (amountInPaise <= 0) {
            return Result.fail("deposit must be positive");
        }
        account.credit(amountInPaise);
        return Result.ok("accepted " + Money.rupees(amountInPaise)
                + " | balance = " + account.balanceLabel());
    }
}

record BalanceEnquiry() implements Transaction {

    public String label() {
        return "BALANCE ENQUIRY";
    }

    public Result execute(ATM atm, Account account) {
        return Result.ok("balance = " + account.balanceLabel());
    }
}
