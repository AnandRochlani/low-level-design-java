/**
 * Five questions, four different sets of answers.
 * Sealed: an ATM has exactly these modes, and the compiler now knows it.
 */
public sealed interface ATMState
        permits IdleState, CardInsertedState, AuthenticatedState, DispensingState {

    String name();

    void insertCard(ATM atm, Card card);

    void enterPin(ATM atm, String pin);

    void select(ATM atm, Transaction transaction);

    void complete(ATM atm);

    void ejectCard(ATM atm);
}

/** No card in the slot. The only useful thing you can do is put one in. */
final class IdleState implements ATMState {

    public String name() {
        return "IDLE";
    }

    public void insertCard(ATM atm, Card card) {
        atm.setCard(card);
        System.out.println("  card accepted: " + card.masked() + " (" + card.holder() + ")");
        atm.setState(new CardInsertedState());
    }

    public void enterPin(ATM atm, String pin) {
        System.out.println("  ! insert a card first");
    }

    public void select(ATM atm, Transaction transaction) {
        System.out.println("  ! insert a card first");
    }

    public void complete(ATM atm) {
        System.out.println("  ! nothing in progress");
    }

    public void ejectCard(ATM atm) {
        System.out.println("  ! there is no card in the machine");
    }
}

/**
 * Card in, not authenticated. This state carries session data - the failed
 * attempt count - which is why a fresh instance is created per card insertion.
 */
final class CardInsertedState implements ATMState {

    private static final int MAX_ATTEMPTS = 3;

    private int failedAttempts = 0;

    public String name() {
        return "CARD_INSERTED";
    }

    public void insertCard(ATM atm, Card card) {
        System.out.println("  ! a card is already in the machine");
    }

    public void enterPin(ATM atm, String pin) {
        Account account = atm.bank().accountFor(atm.card());
        if (account.pinMatches(pin)) {
            System.out.println("  PIN ok | welcome, " + account.holder());
            atm.setState(new AuthenticatedState());
            return;
        }
        failedAttempts++;
        int attemptsLeft = MAX_ATTEMPTS - failedAttempts;
        if (attemptsLeft == 0) {
            System.out.println("  ! wrong PIN | card retained");
            atm.retainCard();
            return;
        }
        System.out.println("  ! wrong PIN | attempts left = " + attemptsLeft);
    }

    public void select(ATM atm, Transaction transaction) {
        System.out.println("  ! enter your PIN first");
    }

    public void complete(ATM atm) {
        System.out.println("  ! nothing in progress");
    }

    public void ejectCard(ATM atm) {
        atm.releaseCard("card returned");
    }
}

/** PIN verified. Transactions are legal here and only here. */
final class AuthenticatedState implements ATMState {

    public String name() {
        return "AUTHENTICATED";
    }

    public void insertCard(ATM atm, Card card) {
        System.out.println("  ! finish this session first");
    }

    public void enterPin(ATM atm, String pin) {
        System.out.println("  ! already authenticated");
    }

    public void select(ATM atm, Transaction transaction) {
        System.out.println("  > " + transaction.label());
        atm.setPending(transaction);
        atm.setState(new DispensingState());
        atm.complete();
    }

    public void complete(ATM atm) {
        System.out.println("  ! nothing in progress");
    }

    public void ejectCard(ATM atm) {
        atm.releaseCard("session ended, card returned");
    }
}

/**
 * The machine is busy. Everything is refused here - that refusal is the reason
 * this state exists at all.
 */
final class DispensingState implements ATMState {

    public String name() {
        return "DISPENSING";
    }

    public void insertCard(ATM atm, Card card) {
        System.out.println("  ! busy, please wait");
    }

    public void enterPin(ATM atm, String pin) {
        System.out.println("  ! busy, please wait");
    }

    public void select(ATM atm, Transaction transaction) {
        System.out.println("  ! busy, please wait");
    }

    public void complete(ATM atm) {
        Transaction transaction = atm.pending();
        Account account = atm.bank().accountFor(atm.card());
        Transaction.Result result = transaction.execute(atm, account);
        System.out.println(result.ok() ? "  " + result.message() : "  ! " + result.message());
        atm.setPending(null);
        atm.setState(new AuthenticatedState());
    }

    public void ejectCard(ATM atm) {
        System.out.println("  ! cannot eject a card mid-transaction");
    }
}
