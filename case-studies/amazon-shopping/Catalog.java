import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** The listings, in insertion order so the demo prints the same way every run. */
public final class Catalog {

    private final LinkedHashMap<String, Product> byId = new LinkedHashMap<>();

    public void add(Product product) {
        byId.put(product.id(), product);
    }

    public Product get(String productId) {
        Product product = byId.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("no such product: " + productId);
        }
        return product;
    }

    public List<Product> searchByCategory(String category) {
        List<Product> hits = new ArrayList<>();
        for (Product product : byId.values()) {
            if (product.category().equalsIgnoreCase(category)) {
                hits.add(product);
            }
        }
        return hits;
    }

    public int size() {
        return byId.size();
    }
}
