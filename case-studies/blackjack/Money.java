/**
 * Money is an {@code int} of paise. Never a double — 0.1 + 0.2 is not 0.3, and a chip
 * that rounds is a chip somebody sues you over.
 */
public final class Money {

    private Money() {
    }

    public static String rupees(int paise) {
        String sign = paise < 0 ? "-" : "";
        int magnitude = Math.abs(paise);
        return sign + "Rs." + (magnitude / 100) + "." + String.format("%02d", magnitude % 100);
    }

    /** Signed, for a net swing: {@code +Rs.150.00}. */
    public static String signed(int paise) {
        return (paise > 0 ? "+" : "") + rupees(paise);
    }
}
