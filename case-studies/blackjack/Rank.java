/**
 * A card's rank.
 *
 * <p>Read {@link #points()} carefully: it is <em>not</em> "the value of this card".
 * A card has no value in blackjack — only a hand does. This is the raw number a hand
 * starts from, with the ace optimistically counted as 11; {@link Hand} demotes aces
 * to 1 while the total is over 21. Naming it {@code points} rather than {@code value}
 * is deliberate: the moment this method is called {@code value()}, somebody sums it
 * across a hand and ships a bug.
 */
public enum Rank {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 10),
    QUEEN("Q", 10),
    KING("K", 10),
    ACE("A", 11);

    private final String label;
    private final int points;

    Rank(String label, int points) {
        this.label = label;
        this.points = points;
    }

    /** Raw points, ace optimistically 11. Only {@link Hand} may interpret this. */
    public int points() {
        return points;
    }

    public boolean isAce() {
        return this == ACE;
    }

    public String label() {
        return label;
    }
}
