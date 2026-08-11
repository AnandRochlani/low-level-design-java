/**
 * Money is an int of paise. Never a double — 0.1 + 0.2 is not 0.3, and a
 * shopping cart is the last place you want that discovered.
 */
public final class Money {

    private Money() {
    }

    public static String format(int paise) {
        String sign = paise < 0 ? "-" : "";
        int abs = Math.abs(paise);
        return sign + "Rs." + (abs / 100) + "." + String.format("%02d", abs % 100);
    }
}
