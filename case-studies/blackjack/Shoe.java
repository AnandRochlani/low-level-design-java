import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The thing you actually deal from in a casino: several decks stacked together,
 * with a cut card marking the point where the shoe is reshuffled.
 *
 * <p>A {@code Deck} class alone cannot answer "how does the house beat card counters",
 * because the answer is "more decks and an early cut card" — both of which live here.
 *
 * <p>Two constructors on purpose: a seeded shuffled shoe (reproducible), and a
 * {@link #stacked(List)} shoe that deals a fixed sequence, which is how the rule
 * scenarios in the demo are made deterministic.
 */
public final class Shoe {

    private final List<Card> cards = new ArrayList<>();
    private final int deckCount;
    private final int cutCardAt;   // reshuffle once this many cards remain
    private final Random random;   // null for a stacked shoe
    private int next = 0;
    private int shuffleCount = 0;

    private Shoe(int deckCount, int cutCardAt, Random random, List<Card> stacked) {
        this.deckCount = deckCount;
        this.cutCardAt = cutCardAt;
        this.random = random;
        if (stacked != null) {
            this.cards.addAll(stacked);
        } else {
            reshuffle();
        }
    }

    /** A real shoe: {@code deckCount} decks, shuffled with a seeded Random so runs reproduce. */
    public static Shoe shuffled(int deckCount, int cutCardAt, long seed) {
        return new Shoe(deckCount, cutCardAt, new Random(seed), null);
    }

    /** A fixed sequence of cards, dealt front to back. Used to pin down rule scenarios. */
    public static Shoe stacked(List<Card> cards) {
        return new Shoe(1, 0, null, cards);
    }

    public Card deal() {
        if (next >= cards.size()) {
            throw new IllegalStateException("shoe exhausted: " + cards.size() + " cards dealt");
        }
        return cards.get(next++);
    }

    public int remaining() {
        return cards.size() - next;
    }

    public int deckCount() {
        return deckCount;
    }

    public int shuffleCount() {
        return shuffleCount;
    }

    /** True once the cut card has surfaced: finish the round, then reshuffle. */
    public boolean cutCardReached() {
        return random != null && remaining() <= cutCardAt;
    }

    public void reshuffle() {
        if (random == null) {
            throw new IllegalStateException("a stacked shoe is never reshuffled");
        }
        cards.clear();
        next = 0;
        for (int deck = 0; deck < deckCount; deck++) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    cards.add(new Card(rank, suit));
                }
            }
        }
        Collections.shuffle(cards, random);
        shuffleCount++;
    }
}
