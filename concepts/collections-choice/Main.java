import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class Main {

    private static final String[] SLOTS = {"A1", "A2", "A3", "B1", "B2", "B3"};
    private static final String[] NAMES = {"Cola", "Chips", "Water", "Gum", "Bar", "Nuts"};

    public static void main(String[] args) {
        System.out.println("== 1. same six slots, three maps, three orders ==");
        Map<String, String> hash = new HashMap<>();
        Map<String, String> linked = new LinkedHashMap<>();
        Map<String, String> tree = new TreeMap<>();
        for (int i = SLOTS.length - 1; i >= 0; i--) {          // loaded B3 first, A1 last
            hash.put(SLOTS[i], NAMES[i]);
            linked.put(SLOTS[i], NAMES[i]);
            tree.put(SLOTS[i], NAMES[i]);
        }
        System.out.println("  load order   : B3 B2 B1 A3 A2 A1");
        System.out.println("  HashMap      : " + hash.keySet());
        System.out.println("  LinkedHashMap: " + linked.keySet());
        System.out.println("  TreeMap      : " + tree.keySet());

        System.out.println("== 2. Map: lookup by key, not a scan ==");
        List<String> asList = new ArrayList<>(List.of(SLOTS));
        System.out.println("  list.indexOf(\"B2\")  = " + asList.indexOf("B2") + "   (walked 5 entries)");
        System.out.println("  linked.get(\"B2\")    = " + linked.get("B2") + "  (one hop, any size)");
        System.out.println("  linked.get(\"Z9\")    = " + linked.get("Z9") + "  (absent is not an error)");

        System.out.println("== 3. Deque: one type, both disciplines ==");
        Deque<String> undo = new ArrayDeque<>();
        undo.push("draw circle");
        undo.push("move circle");
        undo.push("recolour circle");
        System.out.println("  stack  push x3, pop -> " + undo.pop() + ", then " + undo.pop());

        Deque<String> queue = new ArrayDeque<>();
        queue.offer("cust-1");
        queue.offer("cust-2");
        queue.offer("cust-3");
        System.out.println("  queue  offer x3, poll -> " + queue.poll() + ", then " + queue.poll());

        System.out.println("== 4. PriorityQueue: next by priority, not next in line ==");
        PriorityQueue<Request> calls = new PriorityQueue<>(
                Comparator.comparingInt((Request r) -> r.distanceFrom(5))
                        .thenComparingInt(Request::pressedAtSecond));
        calls.offer(new Request(1, 0));
        calls.offer(new Request(9, 2));
        calls.offer(new Request(6, 7));
        calls.offer(new Request(4, 9));
        System.out.println("  arrival order : floor 1, 9, 6, 4");
        System.out.println("  car is at floor 5, serving nearest first:");
        while (!calls.isEmpty()) {
            Request next = calls.poll();
            System.out.println("    -> " + next + "  distance " + next.distanceFrom(5));
        }

        System.out.println("== 5. TreeMap: ordered AND range ==");
        TreeMap<Integer, String> tiers = new TreeMap<>();
        tiers.put(0, "free");
        tiers.put(1000, "basic");
        tiers.put(5000, "pro");
        tiers.put(20000, "enterprise");
        System.out.println("  tiers          : " + tiers);
        System.out.println("  floorKey(7300) : " + tiers.floorKey(7300)
                + "  -> plan " + tiers.floorEntry(7300).getValue());
        System.out.println("  ceilingKey(1200): " + tiers.ceilingKey(1200));
        System.out.println("  subMap(1000,20000): " + tiers.subMap(1000, 20000));
        System.out.println("  firstKey/lastKey : " + tiers.firstKey() + " / " + tiers.lastKey());

        System.out.println("== 6. LinkedHashMap: the LRU cache in one override ==");
        LruCache<String, String> cache = new LruCache<>(3);
        cache.put("A", "1");
        cache.put("B", "2");
        cache.put("C", "3");
        System.out.println("  after put A,B,C : " + cache.keySet());
        cache.get("A");
        System.out.println("  after get(A)    : " + cache.keySet() + "   <- A is now youngest");
        cache.put("D", "4");
        System.out.println("  after put D     : " + cache.keySet() + "   <- B evicted, not A");
    }
}
