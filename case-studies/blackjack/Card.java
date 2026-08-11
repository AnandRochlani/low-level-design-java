/**
 * One playing card. Immutable, no identity of its own, pure data — so it is a record.
 *
 * <p>Note what is NOT here: there is no {@code value()} method. That absence is the
 * entire design decision of this case study.
 */
public record Card(Rank rank, Suit suit) {

    @Override
    public String toString() {
        return rank.label() + suit.symbol();
    }
}
