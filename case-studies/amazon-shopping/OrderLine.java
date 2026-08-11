/**
 * A FROZEN SNAPSHOT of one thing bought, at the price it was bought for.
 *
 * There is no Product reference here on purpose. The title and the unit price
 * are COPIES, taken at checkout. That copy is the whole reason an order total
 * stays put when a seller raises the price ten minutes later.
 */
public record OrderLine(String productId, String title, int unitPriceInPaise, int quantity) {

    public int lineTotalInPaise() {
        return unitPriceInPaise * quantity;
    }

    public String describe() {
        return String.format("%-4s %-26s %d x %-11s = %s",
                productId, title, quantity, Money.format(unitPriceInPaise), Money.format(lineTotalInPaise()));
    }
}
