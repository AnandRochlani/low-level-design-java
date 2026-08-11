/** Value object: paise as int, never double. Every operation returns a new Money. */
public record Money(int paise) {

    public Money {
        if (paise < 0) {
            throw new IllegalArgumentException("money cannot be negative: " + paise);
        }
    }

    public Money plus(Money other) {
        return new Money(paise + other.paise);
    }

    public Money times(int n) {
        return new Money(paise * n);
    }

    @Override
    public String toString() {
        return "Rs." + (paise / 100) + "." + String.format("%02d", paise % 100);
    }
}
