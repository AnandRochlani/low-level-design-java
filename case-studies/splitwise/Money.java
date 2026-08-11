/**
 * Money is an int number of paise. Never a double, never a float.
 * This class only formats it for humans.
 */
public final class Money {

    private Money() {
    }

    public static String format(int paise) {
        String sign = paise < 0 ? "-" : "";
        int abs = Math.abs(paise);
        return sign + "Rs." + (abs / 100) + "." + String.format("%02d", abs % 100);
    }

    /** Same as format(), but always shows the sign so a net position reads at a glance. */
    public static String signed(int paise) {
        if (paise == 0) {
            return "Rs.0.00";
        }
        return (paise > 0 ? "+" : "") + format(paise);
    }

    public static String pad(String s, int width) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < width) {
            b.append(' ');
        }
        return b.toString();
    }
}
