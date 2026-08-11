/** One payment that would settle part of the group: from pays to. */
public record Transaction(User from, User to, int amountInPaise) {

    @Override
    public String toString() {
        return Money.pad(from.name(), 8) + " pays " + Money.pad(to.name(), 8)
                + " " + Money.format(amountInPaise);
    }
}
