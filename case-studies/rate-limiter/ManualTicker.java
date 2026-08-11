import java.util.concurrent.atomic.AtomicLong;

/**
 * A clock you drive by hand. Time only moves when the test says so, which is
 * why this demo prints the same bytes on every machine and every run.
 *
 * AtomicLong because the concurrency scenario reads it from many threads.
 */
public final class ManualTicker implements Ticker {

    private final AtomicLong now;

    public ManualTicker(long startMillis) {
        this.now = new AtomicLong(startMillis);
    }

    @Override
    public long nowMillis() {
        return now.get();
    }

    public void advanceMillis(long millis) {
        now.addAndGet(millis);
    }

    public void advanceSeconds(long seconds) {
        advanceMillis(seconds * 1000);
    }

    public void setSeconds(long seconds) {
        now.set(seconds * 1000);
    }

    public String label() {
        long ms = now.get();
        return String.format("t=%d.%03ds", ms / 1000, ms % 1000);
    }
}
