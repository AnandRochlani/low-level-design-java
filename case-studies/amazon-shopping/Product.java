/**
 * A CATALOG LISTING. Not a thing you can hold.
 *
 * A Product is what the marketing page shows: a title, a category, a seller and
 * the price RIGHT NOW. The price is mutable on purpose — sellers change prices
 * all day, and that is exactly the fact the rest of this design has to survive.
 *
 * A Product has no quantity field. Quantity is not a property of a listing; it
 * is a count of physical units, and those live in Inventory.
 */
public final class Product {

    private final String id;
    private final String title;
    private final String category;
    private final String sellerId;
    private int priceInPaise;

    public Product(String id, String title, String category, String sellerId, int priceInPaise) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.sellerId = sellerId;
        this.priceInPaise = priceInPaise;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String category() {
        return category;
    }

    public String sellerId() {
        return sellerId;
    }

    /** The LIVE price. Anything that must not change later has to copy this. */
    public int priceInPaise() {
        return priceInPaise;
    }

    public void changePrice(int newPriceInPaise) {
        this.priceInPaise = newPriceInPaise;
    }

    @Override
    public String toString() {
        return id + " " + title;
    }
}
