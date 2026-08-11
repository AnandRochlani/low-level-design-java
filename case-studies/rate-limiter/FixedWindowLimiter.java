import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cheapest algorithm there is: one counter per client per calendar window.
 *
 * And it is WRONG at the seam. Two full allowances can land microseconds apart
 * if they straddle a window edge, so the real worst case is 2x the limit.
 * Scenario 3 in Main shows exactly that.
 */
public final class FixedWindowLimiter implements RateLimiter {

    private static final class Counter {
        long windowIndex = -1;
        int count;
    }

    private final int limit;
    private final long windowMillis;
    private final Ticker ticker;
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    public FixedWindowLimiter(int limit, long windowMillis, Ticker ticker) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.ticker = ticker;
    }

    @Override
    public String name() {
        return "fixed-window";
    }

    @Override
    public boolean allow(String clientId) {
        Counter c = counters.computeIfAbsent(clientId, k -> new Counter());
        synchronized (c) {
            long window = ticker.nowMillis() / windowMillis;
            if (window != c.windowIndex) {
                c.windowIndex = window;
                c.count = 0;          // <-- the cliff edge: everything forgiven at once
            }
            if (c.count < limit) {
                c.count++;
                return true;
            }
            return false;
        }
    }
}
