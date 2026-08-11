import java.util.ArrayList;
import java.util.List;

/**
 * Nine labelled scenarios. Everything is deterministic: the rule scenarios deal from a
 * STACKED shoe (a fixed card sequence), and the one genuinely shuffled shoe is seeded with
 * {@code new Random(42)}. Run it a hundred times, get the same transcript a hundred times.
 */
public final class Main {

    private static final int BANKROLL = 100_000;   // Rs.1000.00, in paise
    private static final int BET = 10_000;         // Rs.100.00, in paise

    public static void main(String[] args) {
        System.out.println("Blackjack | money = int paise | rule scenarios deal from a stacked shoe");

        softAceDemotion();
        playerNatural();
        playerBust();
        dealerBusts();
        push();
        soft17Swap();
        twoPlayerRound();
        theShoe();
    }

    // ---------------------------------------------------------------- 1

    private static void softAceDemotion() {
        System.out.println();
        System.out.println("== 1. the ace is not worth a number: one hand, three totals ==");

        Hand hand = new Hand();
        deal(hand, Rank.ACE, Suit.SPADES);
        System.out.println("  " + hand + "        " + hand.trace() + "   -> " + hand.score());

        deal(hand, Rank.NINE, Suit.HEARTS);
        System.out.println("  " + hand + "     " + hand.trace() + "   -> " + hand.score());

        deal(hand, Rank.FIVE, Suit.DIAMONDS);
        System.out.println("  " + hand + "  " + hand.trace() + "   -> " + hand.score());
        System.out.println("  what a Card.value() -> int model reports : " + hand.naiveTotal() + "   <- BUST, and wrong");
        System.out.println("  what the hand actually reports          : " + hand.total() + "   <- still playing");

        Hand two = new Hand();
        deal(two, Rank.ACE, Suit.CLUBS);
        deal(two, Rank.ACE, Suit.HEARTS);
        deal(two, Rank.NINE, Suit.SPADES);
        System.out.println("  " + two + "  " + two.trace() + "   -> " + two.score()
                + "   (two aces, only one can be 11)");
    }

    // ---------------------------------------------------------------- 2

    private static void playerNatural() {
        System.out.println();
        System.out.println("== 2. a natural pays 3:2 ==");
        Shoe shoe = Shoe.stacked(cards(
                Rank.ACE, Suit.SPADES,       // player
                Rank.NINE, Suit.CLUBS,       // dealer up
                Rank.KING, Suit.DIAMONDS,    // player
                Rank.SEVEN, Suit.HEARTS));   // dealer hole
        table(shoe, new StandOnAll17(), seat("Asha", new HitBelow(17))).playRound(BET);
    }

    // ---------------------------------------------------------------- 3

    private static void playerBust() {
        System.out.println();
        System.out.println("== 3. the player busts first - and that is the whole house edge ==");
        Shoe shoe = Shoe.stacked(cards(
                Rank.TEN, Suit.SPADES,
                Rank.EIGHT, Suit.HEARTS,
                Rank.SIX, Suit.DIAMONDS,
                Rank.FIVE, Suit.CLUBS,
                Rank.NINE, Suit.CLUBS));
        table(shoe, new StandOnAll17(), seat("Asha", new HitBelow(17))).playRound(BET);
    }

    // ---------------------------------------------------------------- 4

    private static void dealerBusts() {
        System.out.println();
        System.out.println("== 4. the dealer hits to policy and busts ==");
        Shoe shoe = Shoe.stacked(cards(
                Rank.TEN, Suit.SPADES,
                Rank.SIX, Suit.CLUBS,
                Rank.NINE, Suit.HEARTS,
                Rank.NINE, Suit.DIAMONDS,
                Rank.SEVEN, Suit.SPADES));
        table(shoe, new StandOnAll17(), seat("Asha", new HitBelow(17))).playRound(BET);
    }

    // ---------------------------------------------------------------- 5

    private static void push() {
        System.out.println();
        System.out.println("== 5. a push: the stake comes back, nobody wins ==");
        Shoe shoe = Shoe.stacked(cards(
                Rank.TEN, Suit.SPADES,
                Rank.QUEEN, Suit.DIAMONDS,
                Rank.TEN, Suit.HEARTS,
                Rank.KING, Suit.CLUBS));
        table(shoe, new StandOnAll17(), seat("Asha", new HitBelow(17))).playRound(BET);
    }

    // ---------------------------------------------------------------- 6

    private static void soft17Swap() {
        List<Card> stack = cards(
                Rank.TEN, Suit.SPADES,      // player
                Rank.ACE, Suit.DIAMONDS,    // dealer up
                Rank.NINE, Suit.HEARTS,     // player
                Rank.SIX, Suit.SPADES,      // dealer hole  -> A+6 = soft 17
                Rank.FOUR, Suit.CLUBS);     // the card H17 draws and S17 never sees

        System.out.println();
        System.out.println("== 6a. SAME cards, house rule 1: dealer stands on soft 17 ==");
        table(Shoe.stacked(stack), new StandOnAll17(), seat("Asha", new HitBelow(17))).playRound(BET);

        System.out.println();
        System.out.println("== 6b. SAME cards, house rule 2: dealer hits soft 17 ==");
        table(Shoe.stacked(stack), new HitOnSoft17(), seat("Asha", new HitBelow(17))).playRound(BET);
    }

    // ---------------------------------------------------------------- 7

    private static void twoPlayerRound() {
        System.out.println();
        System.out.println("== 7. two players, one dealer hand, two different answers ==");
        Shoe shoe = Shoe.stacked(cards(
                Rank.TEN, Suit.SPADES,       // Asha
                Rank.FIVE, Suit.HEARTS,      // Bhaskar
                Rank.SEVEN, Suit.DIAMONDS,   // dealer up
                Rank.EIGHT, Suit.DIAMONDS,   // Asha
                Rank.FIVE, Suit.CLUBS,       // Bhaskar
                Rank.NINE, Suit.SPADES,      // dealer hole
                Rank.TEN, Suit.DIAMONDS,     // Bhaskar hits
                Rank.THREE, Suit.HEARTS));   // dealer hits
        Table table = new Table(shoe, new StandOnAll17(), List.of(
                seat("Asha", new HitBelow(17)),
                seat("Bhaskar", new HitBelow(17))));
        table.playRound(BET);
    }

    // ---------------------------------------------------------------- 8

    private static void theShoe() {
        System.out.println();
        System.out.println("== 8. a shoe is not a deck ==");

        Shoe probe = Shoe.shuffled(2, 78, 42);
        StringBuilder top = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            top.append(probe.deal()).append(' ');
        }
        System.out.println("  decks in the shoe   : 2   (104 cards)");
        System.out.println("  cut card placed at  : 78 cards remaining");
        System.out.println("  first 10 off the top: " + top.toString().trim() + "   <- same every run: new Random(42)");

        Shoe shoe = Shoe.shuffled(2, 78, 42);
        Table table = new Table(shoe, new HitOnSoft17(), List.of(seat("Asha", new HitBelow(17))));
        table.playRound(BET);
        System.out.println("  cards left after 1 round : " + shoe.remaining());

        int dealt = 0;
        while (!shoe.cutCardReached()) {
            shoe.deal();
            dealt++;
        }
        System.out.println("  cut card surfaces after  : " + dealt + " more cards, " + shoe.remaining() + " left");
        shoe.reshuffle();
        System.out.println("  reshuffle -> " + shoe.remaining() + " cards, shuffle #" + shoe.shuffleCount()
                + "   (every count a card counter had is now worthless)");
    }

    // ---------------------------------------------------------------- helpers

    private static Table table(Shoe shoe, DealerPolicy policy, Seat seat) {
        return new Table(shoe, policy, List.of(seat));
    }

    private static Seat seat(String name, PlayerBrain brain) {
        return new Seat(name, brain, BANKROLL);
    }

    private static void deal(Hand hand, Rank rank, Suit suit) {
        hand.add(new Card(rank, suit));
    }

    /** Alternating rank/suit pairs, in deal order. */
    private static List<Card> cards(Object... rankSuitPairs) {
        List<Card> list = new ArrayList<>();
        for (int i = 0; i < rankSuitPairs.length; i += 2) {
            list.add(new Card((Rank) rankSuitPairs[i], (Suit) rankSuitPairs[i + 1]));
        }
        return list;
    }
}
