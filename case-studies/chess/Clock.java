/**
 * A clock is something Game CONSULTS. It is not a thread.
 *
 * Because it is an interface, the timeout test below runs in zero real
 * seconds - no sleeps, no flakiness, no wall-clock dependency.
 */
interface Clock {
    void startTurn(Color color);
    void endTurn(Color color);
    long remainingMillis(Color color);

    default boolean hasExpired(Color color) {
        return remainingMillis(color) <= 0;
    }
}
