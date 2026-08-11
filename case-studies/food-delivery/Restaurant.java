import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Side two of the marketplace.
 *
 * The restaurant is NOT a passive catalogue. It owns one decision -- whether it
 * will cook this order -- and that decision is the first of the two independent
 * acceptance gates every order has to pass.
 */
public final class Restaurant {

    private final String id;
    private final String name;
    private final Location location;
    private final int prepMinutes;
    private final int kitchenCapacity;
    private final Map<String, MenuItem> menu = new LinkedHashMap<>();

    private boolean open = true;
    private int cooking = 0;

    public Restaurant(String id, String name, Location location, int prepMinutes, int kitchenCapacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.prepMinutes = prepMinutes;
        this.kitchenCapacity = kitchenCapacity;
    }

    public Restaurant add(MenuItem item) {
        menu.put(item.code(), item);
        return this;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Location location() {
        return location;
    }

    public int prepMinutes() {
        return prepMinutes;
    }

    public boolean isOpen() {
        return open;
    }

    public void close() {
        open = false;
    }

    public Collection<MenuItem> menu() {
        return menu.values();
    }

    public MenuItem item(String code) {
        MenuItem found = menu.get(code);
        if (found == null) {
            throw new IllegalArgumentException(name + " has no item " + code);
        }
        return found;
    }

    /** Gate 1. A real reason to refuse, not a demo flag: the kitchen is full. */
    public boolean canAccept() {
        return open && cooking < kitchenCapacity;
    }

    public String refusalReason() {
        if (!open) {
            return "closed";
        }
        return "kitchen full (" + cooking + "/" + kitchenCapacity + " orders cooking)";
    }

    /** Called only by the service, once the order has actually moved to ACCEPTED. */
    void startCooking() {
        cooking++;
    }

    /** Called when the food leaves the kitchen -- picked up, or the order died after acceptance. */
    void stopCooking() {
        if (cooking > 0) {
            cooking--;
        }
    }

    public String load() {
        return cooking + "/" + kitchenCapacity;
    }

    @Override
    public String toString() {
        return name;
    }
}
