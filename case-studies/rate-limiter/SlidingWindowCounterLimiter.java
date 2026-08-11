import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The production compromise: two counters per client, not a list of timestamps.
 *
 * It estimates the trailing window by weighting the PREVIOUS window's count by
 * how much of it is still in view:
 *
 *     estimate = prevCount * (1 - elapsedFraction) + currentCount
 *
 * Fixed-window memory, near-sliding-window behaviour. It assumes the previous
 * window's traffic was evenly spread, which is exactly the assumption that is
 * false during a burst -- so it can be slightly generous or slightly strict.
 * Both errors are small; the boundary doubling is gone.
 */
public final class SlidingWindowCounterLimiter implements RateLimiter {

    private static final class Windows {
        long index = Long.MIN_VALUE;
        int previous;
        int current;
    }

    private final int limit;
    private final long windowMillis;
    private final Ticker ticker;
    private final Map<String, Windows> state = new ConcurrentHashMap<>();

    public SlidingWindowCounterLimiter(int limit, long windowMillis, Ticker ticker) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.ticker = ticker;
    }

    @Override
    public String name() {
        return "sliding-counter";
    }

    @Override
    public boolean allow(String clientId) {
        Windows w = state.computeIfAbsent(clientId, k -> new Windows());
        synchronized (w) {
            long now = ticker.nowMillis();
            long index = now / windowMillis;
            if (index == w.index + 1) {
                w.previous = w.current;
                w.current = 0;
                w.index = index;
            } else if (index != w.index) {
                w.previous = 0;               // gap: nothing left to remember
                w.current = 0;
                w.index = index;
            }
            double elapsedFraction = (now % windowMillis) / (double) windowMillis;
            double estimate = w.previous * (1.0 - elapsedFraction) + w.current;
            if (estimate < limit) {
                w.current++;
                return true;
            }
            return false;
        }
    }

    /** For the demo only: what the limiter currently believes the trailing count is. */
    public double estimate(String clientId) {
        Windows w = state.get(clientId);
        if (w == null) {
            return 0;
        }
        synchronized (w) {
            long now = ticker.nowMillis();
            double elapsedFraction = (now % windowMillis) / (double) windowMillis;
            return w.previous * (1.0 - elapsedFraction) + w.current;
        }
    }
}
