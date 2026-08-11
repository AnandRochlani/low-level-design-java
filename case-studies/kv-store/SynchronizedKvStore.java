import java.util.Optional;

/**
 * Thread safety as a decorator, not as a rewrite.
 *
 * <p>Every operation on the store already funnels through this one interface, so one lock on
 * one object closes every race — including the read path, because in an LRU cache a read
 * mutates the eviction order. That is exactly why a ReadWriteLock would be wrong here.
 */
public final class SynchronizedKvStore<K, V> implements KvStore<K, V> {

    private final KvStore<K, V> delegate;
    private final Object lock = new Object();

    public SynchronizedKvStore(KvStore<K, V> delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<V> get(K key) {
        synchronized (lock) {
            return delegate.get(key);
        }
    }

    @Override
    public void put(K key, V value) {
        synchronized (lock) {
            delegate.put(key, value);
        }
    }

    @Override
    public void put(K key, V value, long ttlMillis) {
        synchronized (lock) {
            delegate.put(key, value, ttlMillis);
        }
    }

    @Override
    public boolean remove(K key) {
        synchronized (lock) {
            return delegate.remove(key);
        }
    }

    @Override
    public int size() {
        synchronized (lock) {
            return delegate.size();
        }
    }

    @Override
    public Stats stats() {
        synchronized (lock) {
            return delegate.stats();
        }
    }
}
