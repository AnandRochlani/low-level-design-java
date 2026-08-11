import java.util.List;

/**
 * One blackjack table: a shoe, a house rulebook, and the seats.
 *
 * <p>{@code playRound} is the entire turn loop — deal, each seat acts, the dealer follows
 * its policy, everyone settles. Notice what it never contains: an {@code if} about what a
 * card is worth (that is {@link Hand}) and an {@code if} about when the dealer draws
 * (that is {@link DealerPolicy}).
 */
public final class Table {

    /** The four ways a round can end for one seat, and what each pays. */
    public enum Outcome {
        NATURAL("blackjack! pays 3:2"),
        WIN("wins"),
        PUSH("push"),
        LOSE("loses");

        private final String label;

        Outcome(String label) {
            this.label = label;
        }

        /** Net swing on the seat's bankroll, in paise. Integer arithmetic, always. */
        public int netInPaise(int betInPaise) {
            return switch (this) {
                case NATURAL -> betInPaise * 3 / 2;
                case WIN -> betInPaise;
                case PUSH -> 0;
                case LOSE -> -betInPaise;
            };
        }

        public String label() {
            return label;
        }
    }

    private final Shoe shoe;
    private final List<Seat> seats;
    private DealerPolicy policy;

    public Table(Shoe shoe, DealerPolicy policy, List<Seat> seats) {
        this.shoe = shoe;
        this.policy = policy;
        this.seats = seats;
    }

    /** The per-casino config swap. This is the whole reason DealerPolicy is an interface. */
    public void usePolicy(DealerPolicy policy) {
        this.policy = policy;
    }

    public Shoe shoe() {
        return shoe;
    }

    public void playRound(int betInPaise) {
        Hand dealer = new Hand();
        for (Seat seat : seats) {
            seat.startRound(betInPaise);
        }

        // Real deal order: one card to each seat, dealer's up card,
        // a second card to each seat, dealer's hole card.
        for (Seat seat : seats) {
            seat.hand().add(shoe.deal());
        }
        dealer.add(shoe.deal());
        for (Seat seat : seats) {
            seat.hand().add(shoe.deal());
        }
        dealer.add(shoe.deal());

        Card upCard = dealer.cards().get(0);
        Card holeCard = dealer.cards().get(1);

        System.out.println("  house rule   : " + policy.name());
        System.out.println("  dealer shows : " + upCard + " + [face down]");
        for (Seat seat : seats) {
            System.out.println("  " + pad(seat.name()) + " dealt : " + seat.hand()
                    + "  = " + seat.hand().score()
                    + (seat.hand().isNatural() ? "   <- BLACKJACK" : ""));
        }

        boolean dealerNatural = dealer.isNatural();

        for (Seat seat : seats) {
            if (seat.hand().isNatural() || dealerNatural) {
                continue;
            }
            while (true) {
                PlayerBrain.Action action = seat.brain().decide(seat.hand(), upCard);
                if (action == PlayerBrain.Action.STAND) {
                    System.out.println("  " + pad(seat.name()) + " stands: " + seat.hand().score());
                    break;
                }
                Card drawn = shoe.deal();
                seat.hand().add(drawn);
                System.out.println("  " + pad(seat.name()) + " hits  : " + drawn
                        + "  -> " + seat.hand() + " = " + seat.hand().score()
                        + (seat.hand().isBust() ? "   <- BUST" : ""));
                if (seat.hand().isBust()) {
                    break;
                }
            }
        }

        System.out.println("  dealer turns over " + holeCard + " : " + dealer + " = " + dealer.score()
                + (dealerNatural ? "   <- BLACKJACK" : ""));

        boolean anyoneLive = false;
        for (Seat seat : seats) {
            if (!seat.hand().isBust() && !seat.hand().isNatural()) {
                anyoneLive = true;
            }
        }

        if (dealerNatural) {
            System.out.println("  dealer has a natural - the round is over before anyone acts");
        } else if (!anyoneLive) {
            System.out.println("  no live hands left - the dealer does not draw");
        } else {
            while (policy.shouldHit(dealer)) {
                Card drawn = shoe.deal();
                dealer.add(drawn);
                System.out.println("  " + pad("dealer") + " hits  : " + drawn
                        + "  -> " + dealer + " = " + dealer.score()
                        + (dealer.isBust() ? "   <- DEALER BUST" : ""));
            }
            if (!dealer.isBust()) {
                System.out.println("  " + pad("dealer") + " stands: " + dealer.score()
                        + "   (the policy said stop)");
            }
        }

        for (Seat seat : seats) {
            Outcome outcome = outcomeFor(seat.hand(), dealer);
            int net = outcome.netInPaise(seat.betInPaise());
            seat.settle(net);
            System.out.println("  " + pad(seat.name()) + " : " + seat.hand().score()
                    + " vs dealer " + dealer.score()
                    + " -> " + outcome.label()
                    + "  " + Money.signed(net)
                    + "   bankroll " + Money.rupees(seat.bankrollInPaise()));
        }
    }

    private static String pad(String name) {
        return String.format("%-7s", name);
    }

    /** The showdown, and nothing else. Order of these checks IS the rulebook. */
    private Outcome outcomeFor(Hand player, Hand dealer) {
        if (player.isNatural() && dealer.isNatural()) {
            return Outcome.PUSH;
        }
        if (player.isNatural()) {
            return Outcome.NATURAL;
        }
        if (player.isBust()) {
            return Outcome.LOSE;   // the house edge: you bust first, you lose even if the dealer busts too
        }
        if (dealer.isNatural()) {
            return Outcome.LOSE;
        }
        if (dealer.isBust()) {
            return Outcome.WIN;
        }
        if (player.total() > dealer.total()) {
            return Outcome.WIN;
        }
        if (player.total() < dealer.total()) {
            return Outcome.LOSE;
        }
        return Outcome.PUSH;
    }
}
