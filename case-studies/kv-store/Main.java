import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Labelled scenarios for the in-memory KV store + LRU cache case study.
 *
 * <p>Scenarios 1-4 are fully deterministic because the clock is injected. Scenario 5 is a race,
 * so the exact damaged numbers change run to run — the point is that the two halves of the
 * data structure disagree at all.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        ManualClock clock = new ManualClock(1_000L);

        LruEvictionPolicy<String> lru = new LruEvictionPolicy<>();
        InMemoryKvStore<String, String> cache = new InMemoryKvStore<>(3, lru, clock);

        System.out.println("SessionCache | capacity=3 | policy=" + lru.name() + " | clock=manual");

        System.out.println("== 1. put and get: a hit and a miss ==");
        cache.put("u:alpha", "Asha");
        cache.put("u:bravo", "Bilal");
        System.out.println("  get(u:alpha)   = " + show(cache.get("u:alpha")));
        System.out.println("  get(u:ghost)   = " + show(cache.get("u:ghost")));
        System.out.println("  size=" + cache.size() + "  " + cache.stats());

        System.out.println("== 2. eviction at capacity: the order is the design ==");
        cache.put("u:charlie", "Chitra");
        System.out.println("  after 3 puts   " + cache.order());
        System.out.println("  get(u:alpha)   = " + show(cache.get("u:alpha")) + "   <- alpha just became the newest");
        System.out.println("  after get      " + cache.order());
        cache.put("u:delta", "Deepa");
        System.out.println("  after put D    " + cache.order());
        System.out.println("  get(u:bravo)   = " + show(cache.get("u:bravo")) + "   <- BRAVO was evicted, not ALPHA");
        System.out.println("  size=" + cache.size() + "  " + cache.stats());

        System.out.println("== 3. TTL: the clock is injected, so expiry is deterministic ==");
        InMemoryKvStore<String, String> otp = new InMemoryKvStore<>(10, new LruEvictionPolicy<>(), clock);
        otp.put("otp:9876", "441203", 30_000L);
        System.out.printf("  t=%-6d get(otp:9876) = %s%n", clock.nowMillis(), show(otp.get("otp:9876")));
        clock.advance(29_999L);
        System.out.printf("  t=%-6d get(otp:9876) = %s   <- one ms of life left%n",
                clock.nowMillis(), show(otp.get("otp:9876")));
        clock.advance(1L);
        System.out.printf("  t=%-6d get(otp:9876) = %s   <- expired on read, not by a timer%n",
                clock.nowMillis(), show(otp.get("otp:9876")));
        System.out.println("  size=" + otp.size() + "  " + otp.stats());

        System.out.println("== 4. same store, different eviction policy ==");
        InMemoryKvStore<String, String> fifo =
                new InMemoryKvStore<>(3, new FifoEvictionPolicy<>(), clock);
        fifo.put("u:alpha", "Asha");
        fifo.put("u:bravo", "Bilal");
        fifo.put("u:charlie", "Chitra");
        fifo.get("u:alpha");
        fifo.put("u:delta", "Deepa");
        System.out.println("  identical script, policy=" + fifo.policy().name());
        System.out.println("  " + fifo.order());
        System.out.println("  get(u:alpha)   = " + show(fifo.get("u:alpha")) + "   <- ALPHA evicted; reading it bought nothing");
        System.out.println("  get(u:bravo)   = " + show(fifo.get("u:bravo")) + "   <- BRAVO survived");
        System.out.println("  zero lines changed in InMemoryKvStore");

        System.out.println("== 5. six threads, thirty thousand puts ==");
        int threads = 6;
        int perThread = 5_000;
        int expected = threads * perThread;

        LruEvictionPolicy<String> unsafeLru = new LruEvictionPolicy<>();
        InMemoryKvStore<String, String> unsafe =
                new InMemoryKvStore<>(1_000_000, unsafeLru, Clock.SYSTEM);
        String unsafeResult = hammer(unsafe, threads, perThread);
        System.out.println("  UNSAFE  " + unsafeResult);
        System.out.println("          map=" + unsafe.size()
                + "  list=" + describe(unsafeLru.walkLength(expected * 2))
                + "  index=" + unsafeLru.indexSize()
                + "  expected=" + expected);
        System.out.println("          map == list ? " + (unsafe.size() == unsafeLru.walkLength(expected * 2)));

        LruEvictionPolicy<String> safeLru = new LruEvictionPolicy<>();
        KvStore<String, String> safe = new SynchronizedKvStore<>(
                new InMemoryKvStore<>(1_000_000, safeLru, Clock.SYSTEM));
        String safeResult = hammer(safe, threads, perThread);
        System.out.println("  SAFE    " + safeResult);
        System.out.println("          map=" + safe.size()
                + "  list=" + describe(safeLru.walkLength(expected * 2))
                + "  index=" + safeLru.indexSize()
                + "  expected=" + expected);
        System.out.println("          map == list ? " + (safe.size() == safeLru.walkLength(expected * 2)));
    }

    /** Runs {@code threads} writers, each inserting its own disjoint key range. No key collides. */
    private static String hammer(KvStore<String, String> store, int threads, int perThread)
            throws InterruptedException {
        List<Thread> workers = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int id = t;
            Thread worker = new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    store.put("k-" + id + "-" + i, "v");
                }
            });
            workers.add(worker);
        }
        List<Throwable> blowUps = new ArrayList<>();
        for (Thread w : workers) {
            w.setUncaughtExceptionHandler((th, ex) -> blowUps.add(ex));
            w.start();
        }
        for (Thread w : workers) {
            w.join();
        }
        return blowUps.isEmpty()
                ? "no exceptions thrown"
                : blowUps.size() + " thread(s) threw, first = " + blowUps.get(0);
    }

    private static String describe(int walkLength) {
        return walkLength < 0 ? "CORRUPT(cycle or overlong)" : String.valueOf(walkLength);
    }

    private static String show(Optional<String> value) {
        return value.map(v -> "\"" + v + "\"").orElse("<empty>");
    }
}
