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

    public static String pad(String s, int width) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < width) {
            b.append(' ');
        }
        return b.toString();
    }
}
