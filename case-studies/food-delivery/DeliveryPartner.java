/**
 * Side three of the marketplace.
 *
 * A partner is free or not free. That single boolean is the whole reason gate 2
 * can fail independently of gate 1: the restaurant said yes, and there is still
 * nobody to carry the food.
 */
public final class DeliveryPartner {

    private final String id;
    private final String name;
    private Location location;
    private boolean onShift;
    private String currentOrderId;

    public DeliveryPartner(String id, String name, Location location, boolean onShift) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.onShift = onShift;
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

    public boolean isOnShift() {
        return onShift;
    }

    public void goOffShift() {
        onShift = false;
    }

    public boolean isFree() {
        return onShift && currentOrderId == null;
    }

    void take(String orderId) {
        if (currentOrderId != null) {
            throw new IllegalStateException(name + " is already on " + currentOrderId);
        }
        this.currentOrderId = orderId;
    }

    void release(Location droppedAt) {
        this.currentOrderId = null;
        this.location = droppedAt;
    }

    public String status() {
        if (!onShift) {
            return "off-shift";
        }
        return currentOrderId == null ? "free @ " + location : "busy on " + currentOrderId;
    }

    @Override
    public String toString() {
        return name;
    }
}
