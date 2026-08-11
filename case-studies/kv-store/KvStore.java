import java.util.Optional;

/**
 * The API the interviewer asks for, and nothing else.
 *
 * <p>{@code get} returns an {@link Optional} rather than {@code null}, because "absent" and
 * "expired" and "evicted" are all the same answer to a caller: there is no value here.
 */
public interface KvStore<K, V> {

    long NO_TTL = -1L;

    Optional<V> get(K key);

    void put(K key, V value);

    /** Stores a value that stops being visible {@code ttlMillis} after now. */
    void put(K key, V value, long ttlMillis);

    boolean remove(K key);

    int size();

    Stats stats();

    record Stats(long hits, long misses, long evictions, long expirations) {
        @Override
        public String toString() {
            return "hits=" + hits + " misses=" + misses
                    + " evictions=" + evictions + " expired=" + expirations;
        }
    }
}
