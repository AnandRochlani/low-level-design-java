import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token bucket, thread-safe.
 *
 * Tokens are held in MILLI-TOKENS (1000 = one whole token) so refill is integer
 * arithmetic: elapsed_ms * tokensPerSecond == milli-tokens earned. No doubles,
 * no drift, no rounding argument with the interviewer.
 *
 * Two locking decisions worth defending out loud:
 *   1. ConcurrentHashMap + computeIfAbsent -- one bucket per client, created
 *      exactly once even under a stampede.
 *   2. synchronized on the BUCKET, not on the limiter. Client A and client B
 *      never wait for each other. Lesson 34's scalpel, not its sledgehammer.
 */
public final class TokenBucketLimiter implements RateLimiter {

    private static final int MILLI = 1000;

    private static final class Bucket {
        long tokensMilli;
        long lastRefillMillis;

        Bucket(long tokensMilli, long now) {
            this.tokensMilli = tokensMilli;
            this.lastRefillMillis = now;
        }
    }

    private final long capacityMilli;
    private final long refillPerSecond;
    private final Ticker ticker;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public TokenBucketLimiter(int capacity, int refillPerSecond, Ticker ticker) {
        this.capacityMilli = (long) capacity * MILLI;
        this.refillPerSecond = refillPerSecond;
        this.ticker = ticker;
    }

    @Override
    public String name() {
        return "token-bucket";
    }

    @Override
    public boolean allow(String clientId) {
        Bucket bucket = buckets.computeIfAbsent(clientId,
                k -> new Bucket(capacityMilli, ticker.nowMillis()));
        synchronized (bucket) {
            refill(bucket);
            if (bucket.tokensMilli >= MILLI) {
                bucket.tokensMilli -= MILLI;
                return true;
            }
            return false;
        }
    }

    /** Lazy refill: no background thread, no timer. Time is only read when someone asks. */
    private void refill(Bucket bucket) {
        long now = ticker.nowMillis();
        long elapsed = now - bucket.lastRefillMillis;
        if (elapsed <= 0) {
            return;
        }
        bucket.tokensMilli = Math.min(capacityMilli, bucket.tokensMilli + elapsed * refillPerSecond);
        bucket.lastRefillMillis = now;
    }

    /** For the demo only. */
    public String tokens(String clientId) {
        Bucket bucket = buckets.get(clientId);
        if (bucket == null) {
            return String.format("%.1f", capacityMilli / (double) MILLI);
        }
        synchronized (bucket) {
            refill(bucket);
            return String.format("%.1f", bucket.tokensMilli / (double) MILLI);
        }
    }
}
