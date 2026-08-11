/**
 * The clock, as a dependency.
 *
 * Every rate limiter is a function of TIME. If it reads the wall clock directly
 * you cannot unit-test it, you cannot demo it, and you cannot reproduce a bug --
 * you can only sleep and hope. One interface fixes all three.
 *
 * Called Ticker rather than Clock only so it can never be confused with
 * java.time.Clock. In an interview, call it Clock.
 */
@FunctionalInterface
public interface Ticker {

    long nowMillis();

    /** Production. Never used by this demo -- that is the point. */
    static Ticker system() {
        return System::currentTimeMillis;
    }
}
