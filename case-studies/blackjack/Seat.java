/**
 * A player at the table: a name, a bankroll, a brain, a bet, and — right here — ONE hand.
 *
 * <p>That last field is the honest limitation of this model. Splitting a pair turns one
 * hand into a list of hands, and every loop that says {@code seat.hand()} becomes a loop
 * over {@code seat.hands()}. See the debrief: this field is where that follow-up lands.
 */
public final class Seat {

    private final String name;
    private final PlayerBrain brain;
    private int bankrollInPaise;
    private int betInPaise;
    private Hand hand = new Hand();

    public Seat(String name, PlayerBrain brain, int bankrollInPaise) {
        this.name = name;
        this.brain = brain;
        this.bankrollInPaise = bankrollInPaise;
    }

    public void startRound(int betInPaise) {
        if (betInPaise > bankrollInPaise) {
            throw new IllegalStateException(name + " cannot cover a bet of " + Money.rupees(betInPaise));
        }
        this.betInPaise = betInPaise;
        this.hand = new Hand();
    }

    public void settle(int netInPaise) {
        bankrollInPaise += netInPaise;
    }

    public String name() {
        return name;
    }

    public PlayerBrain brain() {
        return brain;
    }

    public Hand hand() {
        return hand;
    }

    public int betInPaise() {
        return betInPaise;
    }

    public int bankrollInPaise() {
        return bankrollInPaise;
    }
}
