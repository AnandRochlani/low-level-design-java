import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The store. Owns the data; delegates every ordering decision to an {@link EvictionPolicy}
 * and every reading of the wall clock to a {@link Clock}.
 *
 * <p>Not thread-safe on purpose — see {@link SynchronizedKvStore}.
 */
public final class InMemoryKvStore<K, V> implements KvStore<K, V> {

    private record Entry<V>(V value, long expiresAt) {}

    private final int capacity;
    private final Clock clock;
    private final EvictionPolicy<K> policy;
    private final Map<K, Entry<V>> entries = new HashMap<>();

    private long hits;
    private long misses;
    private long evictions;
    private long expirations;

    public InMemoryKvStore(int capacity, EvictionPolicy<K> policy, Clock clock) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be >= 1, was " + capacity);
        }
        this.capacity = capacity;
        this.policy = policy;
        this.clock = clock;
    }

    @Override
    public Optional<V> get(K key) {
        Entry<V> entry = entries.get(key);
        if (entry == null) {
            misses++;
            return Optional.empty();
        }
        if (clock.nowMillis() >= entry.expiresAt()) {
            // Lazy expiry: the entry died some time ago, we only notice on the read that touches it.
            entries.remove(key);
            policy.keyRemoved(key);
            expirations++;
            misses++;
            return Optional.empty();
        }
        hits++;
        policy.keyAccessed(key);
        return Optional.of(entry.value());
    }

    @Override
    public void put(K key, V value) {
        put(key, value, NO_TTL);
    }

    @Override
    public void put(K key, V value, long ttlMillis) {
        long expiresAt = ttlMillis == NO_TTL ? Long.MAX_VALUE : clock.nowMillis() + ttlMillis;

        if (entries.containsKey(key)) {          // overwrite: no eviction, but it counts as a use
            entries.put(key, new Entry<>(value, expiresAt));
            policy.keyAccessed(key);
            return;
        }
        if (entries.size() >= capacity) {        // evict BEFORE inserting, never after
            K victim = policy.evictKey();
            if (victim != null) {
                entries.remove(victim);
                evictions++;
            }
        }
        entries.put(key, new Entry<>(value, expiresAt));
        policy.keyInserted(key);
    }

    @Override
    public boolean remove(K key) {
        if (entries.remove(key) == null) {
            return false;
        }
        policy.keyRemoved(key);
        return true;
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public Stats stats() {
        return new Stats(hits, misses, evictions, expirations);
    }

    /** Demo helper: the eviction order, newest use first. */
    public String order() {
        return policy.name() + " order (newest first): " + policy.orderNewestFirst();
    }

    public EvictionPolicy<K> policy() {
        return policy;
    }
}
