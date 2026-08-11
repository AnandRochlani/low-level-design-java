/**
 * The context. It holds the hardware and the session; the current state decides
 * what any given button press is allowed to mean.
 */
public class ATM {

    private final String id;
    private final Bank bank;
    private final CashDispenser dispenser = new CashDispenser();

    private ATMState state = new IdleState();
    private Card card;
    private Transaction pending;

    public ATM(String id, Bank bank) {
        this.id = id;
        this.bank = bank;
    }

    // ---- the public panel: five buttons, five one-line delegations ----

    public void insertCard(Card card) {
        state.insertCard(this, card);
    }

    public void enterPin(String pin) {
        state.enterPin(this, pin);
    }

    public void select(Transaction transaction) {
        state.select(this, transaction);
    }

    public void complete() {
        state.complete(this);
    }

    public void ejectCard() {
        state.ejectCard(this);
    }

    // ---- session plumbing: package-private, so only states can drive it ----

    void setState(ATMState next) {
        System.out.println("    [" + state.name() + " -> " + next.name() + "]");
        this.state = next;
    }

    void setCard(Card card) {
        this.card = card;
    }

    Card card() {
        return card;
    }

    Bank bank() {
        return bank;
    }

    CashDispenser dispenser() {
        return dispenser;
    }

    void setPending(Transaction transaction) {
        this.pending = transaction;
    }

    Transaction pending() {
        return pending;
    }

    void releaseCard(String reason) {
        System.out.println("  " + reason + ": " + card.masked());
        this.card = null;
        setState(new IdleState());
    }

    void retainCard() {
        this.card = null;
        setState(new IdleState());
    }

    // ---- operator side ----

    public void loadCash(int denomination, int count) {
        dispenser.load(denomination, count);
    }

    public String id() {
        return id;
    }

    public String stateName() {
        return state.name();
    }

    public String cashOnHand() {
        return dispenser.cashOnHand();
    }
}
