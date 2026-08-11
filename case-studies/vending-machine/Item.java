/** An item the machine can sell. Immutable: a record, not a class. */
public record Item(String code, String name, int priceInPaise) {

    public String priceLabel() {
        return "Rs." + (priceInPaise / 100);
    }
}
