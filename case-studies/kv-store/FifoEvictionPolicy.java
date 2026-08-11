import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Oldest arrival dies first. Reads do not change the order — that is the entire difference
 * from LRU, and it is why FIFO needs no hand-rolled list: a LinkedHashSet already remembers
 * insertion order, and nothing ever has to be re-ordered.
 */
public final class FifoEvictionPolicy<K> implements EvictionPolicy<K> {

    private final Set<K> arrivals = new LinkedHashSet<>();

    @Override
    public void keyInserted(K key) {
        arrivals.add(key);
    }

    @Override
    public void keyAccessed(K key) {
        // Deliberately empty. FIFO does not care that you read it.
    }

    @Override
    public void keyRemoved(K key) {
        arrivals.remove(key);
    }

    @Override
    public K evictKey() {
        Iterator<K> it = arrivals.iterator();
        if (!it.hasNext()) {
            return null;
        }
        K victim = it.next();
        it.remove();
        return victim;
    }

    @Override
    public List<K> orderNewestFirst() {
        List<K> out = new ArrayList<>(arrivals);
        Collections.reverse(out);
        return out;
    }

    @Override
    public String name() {
        return "FIFO";
    }
}
