/**
 * A card's suit. Carries zero point value in blackjack — it exists only so a card
 * is a distinguishable object (and so a shoe can legitimately contain four 8s per deck).
 */
public enum Suit {
    SPADES("♠"),
    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣");

    private final String symbol;

    Suit(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }
}
