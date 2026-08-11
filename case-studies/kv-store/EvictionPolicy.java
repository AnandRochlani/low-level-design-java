import java.util.List;

/**
 * Which key dies when the store is full.
 *
 * <p>The policy owns the <em>ordering</em> structure; the store owns the data. That split is
 * the whole reason this design is more than a LeetCode answer: swapping LRU for FIFO or LFU
 * touches exactly one implementation of this interface and nothing else.
 */
public interface EvictionPolicy<K> {

    /** Called on a read hit, and on an overwrite of an existing key. */
    void keyAccessed(K key);

    /** Called when a brand-new key enters the store. */
    void keyInserted(K key);

    /** Called when a key leaves the store for any reason other than eviction. */
    void keyRemoved(K key);

    /** Picks the victim and forgets it. Returns {@code null} only if the policy is empty. */
    K evictKey();

    /** Debug view: victims first is NOT guaranteed — each policy documents its own order. */
    List<K> orderNewestFirst();

    String name();
}
