import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Slot code -> the item in that slot, and how many are left. */
public class Inventory {

    private final Map<String, Item> items = new LinkedHashMap<>();
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    public void load(Item item, int quantity) {
        items.put(item.code(), item);
        counts.merge(item.code(), quantity, Integer::sum);
    }

    public Optional<Item> find(String code) {
        return Optional.ofNullable(items.get(code));
    }

    public boolean isAvailable(String code) {
        return counts.getOrDefault(code, 0) > 0;
    }

    public void removeOne(String code) {
        counts.computeIfPresent(code, (k, v) -> v - 1);
    }

    public int remaining(String code) {
        return counts.getOrDefault(code, 0);
    }
}
