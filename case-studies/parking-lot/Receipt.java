/** No identity, no behaviour beyond formatting: a record. */
public record Receipt(Ticket ticket, long minutes, int feeInPaise, String pricingName) {

    public String feeLabel() {
        return "Rs." + (feeInPaise / 100);
    }
}
