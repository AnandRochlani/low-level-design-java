/**
 * The account owns the money and the PIN. The card does not.
 * debit/credit are package-private: only transactions in this package move money.
 */
public class Account {

    private final String id;
    private final String holder;
    private final String pin;
    private int balanceInPaise;

    public Account(String id, String holder, String pin, int openingBalanceInPaise) {
        this.id = id;
        this.holder = holder;
        this.pin = pin;
        this.balanceInPaise = openingBalanceInPaise;
    }

    public String id() {
        return id;
    }

    public String holder() {
        return holder;
    }

    /** In a real bank this compares a hash, and it happens on the bank's server, not the ATM. */
    public boolean pinMatches(String candidate) {
        return pin.equals(candidate);
    }

    public int balanceInPaise() {
        return balanceInPaise;
    }

    public String balanceLabel() {
        return Money.rupees(balanceInPaise);
    }

    public boolean canDebit(int amountInPaise) {
        return amountInPaise > 0 && amountInPaise <= balanceInPaise;
    }

    void debit(int amountInPaise) {
        this.balanceInPaise -= amountInPaise;
    }

    void credit(int amountInPaise) {
        this.balanceInPaise += amountInPaise;
    }
}
