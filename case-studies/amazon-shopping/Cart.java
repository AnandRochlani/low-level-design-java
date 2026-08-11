import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A cart is NOT a small order.
 *
 * It holds product ids and quantities — no prices. Every total is computed from
 * the live catalog at the moment you ask, which is why a price change is visible
 * in the cart instantly and invisible in an order forever.
 */
public final class Cart {

    private final String customerId;
    private final LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();

    public Cart(String customerId) {
        this.customerId = customerId;
    }

    public String customerId() {
        return customerId;
    }

    public void add(String productId, int quantity) {
        quantities.merge(productId, quantity, Integer::sum);
    }

    public void remove(String productId) {
        quantities.remove(productId);
    }

    public boolean isEmpty() {
        return quantities.isEmpty();
    }

    public Map<String, Integer> lines() {
        return Collections.unmodifiableMap(quantities);
    }

    /** Live prices. Ask twice on either side of a price change and you get two answers. */
    public int subtotalInPaise(Catalog catalog) {
        int total = 0;
        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            total += catalog.get(line.getKey()).priceInPaise() * line.getValue();
        }
        return total;
    }

    public void clear() {
        quantities.clear();
    }

    public String describe() {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(line.getKey()).append(" x").append(line.getValue());
        }
        return text.length() == 0 ? "(empty)" : text.toString();
    }
}
