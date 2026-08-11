import java.util.HashMap;
import java.util.Map;

/**
 * THE WRONG TURN -- kept in the project on purpose.
 *
 * The arithmetic is identical to TokenBucketLimiter. Every line reads correctly.
 * It passes every single-threaded test you can write. And it does not hold the
 * limit, because "read tokens / decide / write tokens" is three steps, and two
 * threads can interleave inside them: both read 100, both decide yes, both
 * write 99. One token spent, two requests through.
 *
 * Thread.onSpinWait() below does not CAUSE the bug -- it only widens the window
 * so you see it in one run instead of one run in fifty.
 */
public final class UnsafeTokenBucket implements RateLimiter {

    private static final int MILLI = 1000;

    private static final class Bucket {
        long tokensMilli;
        long lastRefillMillis;
    }

    private final long capacityMilli;
    private final long refillPerSecond;
    private final Ticker ticker;
    private final Map<String, Bucket> buckets = new HashMap<>();

    public UnsafeTokenBucket(int capacity, int refillPerSecond, Ticker ticker) {
        this.capacityMilli = (long) capacity * MILLI;
        this.refillPerSecond = refillPerSecond;
        this.ticker = ticker;
    }

    /**
     * Pre-create the bucket so the demo isolates ONE bug. A plain HashMap being
     * written by many threads is a second, uglier bug, and mixing them teaches
     * nothing.
     */
    public void register(String clientId) {
        Bucket b = new Bucket();
        b.tokensMilli = capacityMilli;
        b.lastRefillMillis = ticker.nowMillis();
        buckets.put(clientId, b);
    }

    @Override
    public String name() {
        return "token-bucket (UNSYNCHRONISED)";
    }

    @Override
    public boolean allow(String clientId) {
        Bucket bucket = buckets.get(clientId);

        long now = ticker.nowMillis();
        long elapsed = now - bucket.lastRefillMillis;
        if (elapsed > 0) {
            bucket.tokensMilli = Math.min(capacityMilli, bucket.tokensMilli + elapsed * refillPerSecond);
            bucket.lastRefillMillis = now;
        }

        long available = bucket.tokensMilli;   // 1. READ
        if (available < MILLI) {               // 2. DECIDE
            return false;
        }
        for (int i = 0; i < 400; i++) {        //    <- the gap every thread walks into
            Thread.onSpinWait();               //       (stands in for the real work a real
        }                                      //        handler does between check and act)
        bucket.tokensMilli = available - MILLI; // 3. WRITE
        return true;
    }

    public String tokens(String clientId) {
        Bucket bucket = buckets.get(clientId);
        return String.format("%.1f", bucket.tokensMilli / (double) MILLI);
    }
}
