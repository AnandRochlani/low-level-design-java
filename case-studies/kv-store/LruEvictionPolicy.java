import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Least-recently-used order, O(1) in both directions.
 *
 * <p>A HashMap alone can find a key in O(1) but cannot say which key is oldest.
 * A list alone knows the order but finds a key in O(n). Neither is enough, so we keep both
 * and make them point at each other: the map's value IS the list node.
 */
public final class LruEvictionPolicy<K> implements EvictionPolicy<K> {

    /** Doubly linked so a node can unlink itself without a search. */
    private static final class Node<K> {
        final K key;
        Node<K> prev;
        Node<K> next;

        Node(K key) {
            this.key = key;
        }
    }

    private final Map<K, Node<K>> index = new HashMap<>();

    /** Sentinels: head.next is the newest, tail.prev is the victim. No null checks anywhere. */
    private final Node<K> head = new Node<>(null);
    private final Node<K> tail = new Node<>(null);

    public LruEvictionPolicy() {
        head.next = tail;
        tail.prev = head;
    }

    @Override
    public void keyInserted(K key) {
        Node<K> node = new Node<>(key);
        index.put(key, node);
        linkAfterHead(node);
    }

    @Override
    public void keyAccessed(K key) {
        Node<K> node = index.get(key);
        if (node == null) {
            return;
        }
        unlink(node);
        linkAfterHead(node);
    }

    @Override
    public void keyRemoved(K key) {
        Node<K> node = index.remove(key);
        if (node != null) {
            unlink(node);
        }
    }

    @Override
    public K evictKey() {
        Node<K> victim = tail.prev;
        if (victim == head) {
            return null;
        }
        unlink(victim);
        index.remove(victim.key);
        return victim.key;
    }

    private void linkAfterHead(Node<K> node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    private void unlink(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    @Override
    public List<K> orderNewestFirst() {
        List<K> out = new ArrayList<>();
        for (Node<K> n = head.next; n != tail; n = n.next) {
            out.add(n.key);
        }
        return out;
    }

    /** Walks the list. Returns -1 if the chain is longer than {@code limit} (i.e. corrupted). */
    public int walkLength(int limit) {
        int count = 0;
        for (Node<K> n = head.next; n != tail; n = n.next) {
            if (n == null || ++count > limit) {
                return -1;
            }
        }
        return count;
    }

    public int indexSize() {
        return index.size();
    }

    @Override
    public String name() {
        return "LRU";
    }
}
