/**
 * Time, as a dependency.
 *
 * <p>Nothing in the store calls {@code System.currentTimeMillis()} directly, so
 * expiry is testable: production passes {@link #SYSTEM}, tests pass a
 * {@link ManualClock} they move by hand.
 */
public interface Clock {

    long nowMillis();

    /** The production clock: one lambda. */
    Clock SYSTEM = System::currentTimeMillis;
}
