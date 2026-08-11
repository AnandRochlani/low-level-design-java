import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Narrated demo. Every scenario runs on a ManualTicker, so time is data and the
 * output is byte-identical on every machine -- except scenario 6, where the
 * whole point is that the number is unpredictable.
 */
public class Main {

    private static final long MINUTE = 60_000L;

    public static void main(String[] args) throws InterruptedException {

        // ================= 1. TOKEN BUCKET: BURST, THEN THROTTLE =================
        System.out.println("== 1. token bucket: capacity 5, refill 1 token/sec ==");
        ManualTicker clock = new ManualTicker(0);
        TokenBucketLimiter bucket = new TokenBucketLimiter(5, 1, clock);
        System.out.println("  " + clock.label() + "  8 requests, all in the same instant");
        System.out.println("  " + fire(bucket, "key-A", 8) + "   tokens left " + bucket.tokens("key-A"));
        System.out.println("  -> a full bucket is a licence to burst. That is the feature, not a bug.");
        System.out.println();

        // ================= 2. REFILL OVER TIME =================
        System.out.println("== 2. same bucket, three seconds later ==");
        clock.advanceSeconds(3);
        System.out.println("  " + clock.label() + "  tokens refilled to " + bucket.tokens("key-A") + ", fire 5");
        System.out.println("  " + fire(bucket, "key-A", 5) + "   tokens left " + bucket.tokens("key-A"));
        clock.advanceMillis(1500);
        System.out.println("  " + clock.label() + "  1.5s later -> " + bucket.tokens("key-A")
                + " tokens (a partial token is still not a request)");
        System.out.println("  " + fire(bucket, "key-A", 3) + "   tokens left " + bucket.tokens("key-A"));
        System.out.println();

        // ================= 3. THE FIXED-WINDOW BOUNDARY BURST =================
        System.out.println("== 3. the boundary burst: 5 requests per 60s, fired at t=55s and t=61s ==");
        ManualTicker c3 = new ManualTicker(0);
        FixedWindowLimiter fixed = new FixedWindowLimiter(5, MINUTE, c3);
        SlidingWindowLogLimiter log = new SlidingWindowLogLimiter(5, MINUTE, c3);
        SlidingWindowCounterLimiter counter = new SlidingWindowCounterLimiter(5, MINUTE, c3);

        c3.setSeconds(55);
        System.out.println("  " + c3.label() + "   (window 0)");
        System.out.println("    " + pad(fixed.name()) + fire(fixed, "key-B", 5));
        System.out.println("    " + pad(log.name()) + fire(log, "key-B", 5));
        System.out.println("    " + pad(counter.name()) + fire(counter, "key-B", 5));

        c3.setSeconds(61);
        System.out.println("  " + c3.label() + "   (window 1 -- six seconds later)");
        System.out.println("    " + pad(fixed.name()) + fire(fixed, "key-B", 5)
                + "   <-- 10 requests in 6 seconds, limit was 5 per 60");
        System.out.println("    " + pad(log.name()) + fire(log, "key-B", 5)
                + "   " + log.retained("key-B") + " timestamps still in the window");
        System.out.println("    " + pad(counter.name()) + fire(counter, "key-B", 5)
                + String.format("   estimate now %.2f", counter.estimate("key-B")));
        System.out.println();

        // ================= 4. WHY THE COUNTER LET ONE THROUGH =================
        System.out.println("== 4. the sliding counter's arithmetic, at t=61s ==");
        System.out.println("    previous window count = 5, elapsed into window 1 = 1s of 60 = 1.67%");
        System.out.println("    estimate = 5 * (1 - 0.0167) + 0 = 4.92  ->  4.92 < 5, so ONE gets in");
        System.out.println("    then     = 5 * (1 - 0.0167) + 1 = 5.92  ->  the rest are refused");
        System.out.println("    exact would say 5. It says 4.92. That 0.08 is the price of two ints.");
        System.out.println();

        // ================= 5. PER-CLIENT ISOLATION =================
        System.out.println("== 5. one limiter, independent clients ==");
        ManualTicker c5 = new ManualTicker(0);
        TokenBucketLimiter shared = new TokenBucketLimiter(3, 1, c5);
        System.out.println("  key-C  " + fire(shared, "key-C", 5) + "   tokens left " + shared.tokens("key-C"));
        System.out.println("  key-D  " + fire(shared, "key-D", 5) + "   tokens left " + shared.tokens("key-D"));
        System.out.println("  -> key-C exhausting itself does not cost key-D a single token.");
        System.out.println();

        // ================= 6. THE CONCURRENCY PROOF =================
        System.out.println("== 6. 200 threads x 20 requests = 4000 attempts, bucket holds 100 ==");
        System.out.println("     (clock frozen, so the correct answer is EXACTLY 100)");

        ManualTicker c6 = new ManualTicker(0);
        UnsafeTokenBucket unsafe = new UnsafeTokenBucket(100, 1, c6);
        unsafe.register("key-E");
        int leaked = hammer(unsafe, "key-E", 200, 20);
        System.out.println("  " + pad(unsafe.name(), 34) + "allowed " + leaked
                + "   over by " + (leaked - 100) + "   tokens left " + unsafe.tokens("key-E"));

        ManualTicker c7 = new ManualTicker(0);
        TokenBucketLimiter safe = new TokenBucketLimiter(100, 1, c7);
        int held = hammer(safe, "key-F", 200, 20);
        System.out.println("  " + pad(safe.name(), 34) + "allowed " + held
                + "   over by " + (held - 100) + "   tokens left " + safe.tokens("key-F"));
        System.out.println();
        System.out.println("  the unsafe number changes every run. that is the whole problem with it.");
    }

    // ---------- helpers ----------

    /** Fires n requests and renders the verdicts: + allowed, x refused. */
    private static String fire(RateLimiter limiter, String client, int n) {
        StringBuilder marks = new StringBuilder("[");
        int allowed = 0;
        for (int i = 0; i < n; i++) {
            boolean ok = limiter.allow(client);
            marks.append(ok ? '+' : 'x');
            if (ok) {
                allowed++;
            }
        }
        marks.append(']');
        return marks + "  " + allowed + "/" + n + " allowed";
    }

    /**
     * All threads block on one latch, then start together. Without the latch the
     * first threads finish before the last ones start and the race never happens.
     */
    private static int hammer(RateLimiter limiter, String client, int threads, int perThread)
            throws InterruptedException {
        AtomicInteger allowed = new AtomicInteger();
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                try {
                    startGate.await();
                    for (int i = 0; i < perThread; i++) {
                        if (limiter.allow(client)) {
                            allowed.incrementAndGet();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
            worker.start();
        }
        startGate.countDown();
        done.await();
        return allowed.get();
    }

    private static String pad(String s) {
        return pad(s, 18);
    }

    private static String pad(String s, int width) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < width) {
            b.append(' ');
        }
        return b.toString();
    }
}
