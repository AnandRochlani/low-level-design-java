import java.util.ArrayList;
import java.util.List;

/**
 * A collection of cards, and the only object in this system that knows what cards are worth.
 *
 * <p>The rule: sum every card with the ace at 11, then demote aces to 1, one at a time,
 * while the total is over 21. That single loop is the whole soft-ace rule.
 */
public final class Hand {

    /** A hand's value, plus whether an ace is still being counted as 11. */
    public record Score(int total, boolean soft) {

        public boolean bust() {
            return total > 21;
        }

        @Override
        public String toString() {
            return total + (soft ? " (soft)" : " (hard)");
        }
    }

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(card);
    }

    public List<Card> cards() {
        return List.copyOf(cards);
    }

    public int size() {
        return cards.size();
    }

    /** The value of this hand. Computed from the cards every time — never cached, never stored. */
    public Score score() {
        int total = 0;
        int aces = 0;
        for (Card card : cards) {
            total += card.rank().points();
            if (card.rank().isAce()) {
                aces++;
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10;   // this ace stops being 11 and becomes 1
            aces--;
        }
        return new Score(total, aces > 0);
    }

    public int total() {
        return score().total();
    }

    public boolean isSoft() {
        return score().soft();
    }

    public boolean isBust() {
        return score().bust();
    }

    /** 21 on the first two cards, and only on the first two cards. */
    public boolean isNatural() {
        return cards.size() == 2 && total() == 21;
    }

    /**
     * What a {@code Card.value() -> int} model would report: every ace nailed to 11,
     * no demotion, no context. Present only so the demo can print the wrong answer
     * beside the right one.
     */
    public int naiveTotal() {
        int total = 0;
        for (Card card : cards) {
            total += card.rank().points();
        }
        return total;
    }

    /** Human-readable arithmetic, printed step by step, demotions included. */
    public String trace() {
        StringBuilder line = new StringBuilder();
        int total = 0;
        int aces = 0;
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            if (i > 0) {
                line.append(" + ");
            }
            line.append(card.rank().points());
            total += card.rank().points();
            if (card.rank().isAce()) {
                aces++;
            }
        }
        line.append(" = ").append(total);
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
            line.append(" > 21, demote an ace -> ").append(total);
        }
        return line.toString();
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (Card card : cards) {
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(card);
        }
        return out.toString();
    }
}
