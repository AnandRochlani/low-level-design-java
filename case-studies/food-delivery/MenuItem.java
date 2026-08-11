/** One dish on one restaurant's menu. State, no behaviour, no identity of its own -> record. */
public record MenuItem(String code, String name, int priceInPaise, boolean veg) {

    public String label() {
        return (veg ? "[v] " : "[n] ") + name;
    }
}
