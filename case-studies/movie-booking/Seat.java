/** One physical seat in a hall. Identity is (row, number) - two "A5"s in different halls are different seats. */
public record Seat(String id, SeatType type, int priceInPaise) {

    public String priceLabel() {
        return "Rs." + (priceInPaise / 100);
    }
}
