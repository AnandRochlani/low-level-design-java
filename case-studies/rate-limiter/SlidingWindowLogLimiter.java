import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Exact. Keeps the timestamp of every allowed request and counts the ones still
 * inside the trailing window.
 *
 * The cost is the honesty: memory is O(limit) PER CLIENT. A million clients at
 * 1000 requests/minute is a million deques. Say that out loud before the
 * interviewer says it to you.
 */
public final class SlidingWindowLogLimiter implements RateLimiter {

    private final int limit;
    private final long windowMillis;
    private final Ticker ticker;
    private final Map<String, Deque<Long>> log = new ConcurrentHashMap<>();

    public SlidingWindowLogLimiter(int limit, long windowMillis, Ticker ticker) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.ticker = ticker;
    }

    @Override
    public String name() {
        return "sliding-log";
    }

    @Override
    public boolean allow(String clientId) {
        Deque<Long> hits = log.computeIfAbsent(clientId, k -> new ArrayDeque<>());
        synchronized (hits) {
            long now = ticker.nowMillis();
            long cutoff = now - windowMillis;
            while (!hits.isEmpty() && hits.peekFirst() <= cutoff) {
                hits.pollFirst();          // the window slides, one request at a time
            }
            if (hits.size() < limit) {
                hits.addLast(now);
                return true;
            }
            return false;
        }
    }

    /** For the demo only: how many timestamps we are currently paying to store. */
    public int retained(String clientId) {
        Deque<Long> hits = log.get(clientId);
        if (hits == null) {
            return 0;
        }
        synchronized (hits) {
            return hits.size();
        }
    }
}
