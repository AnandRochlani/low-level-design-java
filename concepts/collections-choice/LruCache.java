import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The whole LRU cache. LinkedHashMap in access-order mode + one overridden hook.
 * accessOrder = true means a get() moves the entry to the young end.
 */
public class LruCache<K, V> extends LinkedHashMap<K, V> {

    private final int capacity;

    public LruCache(int capacity) {
        super(16, 0.75f, true);   // true = access order, not insertion order
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}
