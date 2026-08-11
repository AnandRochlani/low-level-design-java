import java.util.Locale;

/**
 * Money is an int number of PAISE everywhere in this project.
 * Never a double: 0.1 + 0.2 != 0.3, and this is somebody's bank balance.
 */
public final class Money {

    private static final Locale INDIA = Locale.forLanguageTag("en-IN");

    private Money() {
    }

    /** Rupees -> paise. The only place a rupee number is allowed to exist. */
    public static int paise(int rupees) {
        return rupees * 100;
    }

    /** Paise -> a human-readable label. */
    public static String rupees(int paise) {
        return String.format(INDIA, "Rs.%,d", paise / 100);
    }
}
