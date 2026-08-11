import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One branch: its tables, its menu, and the orders currently running.
 *
 * Deliberately thin. It routes and it enforces "you cannot open an order on a
 * table nobody is sitting at" -- everything interesting lives in Order.
 */
public final class Restaurant {

    private final String branch;
    private final Map<String, DiningTable> tables = new LinkedHashMap<>();
    private final Map<String, MenuItem> menu = new LinkedHashMap<>();
    private final Map<String, Order> openOrders = new LinkedHashMap<>();   // tableId -> order
    private final List<OrderListener> listeners = new ArrayList<>();
    private int nextOrderId = 1;

    public Restaurant(String branch) { this.branch = branch; }

    public String branch() { return branch; }

    public void addTable(DiningTable table) { tables.put(table.id(), table); }

    public void addMenuItem(MenuItem item) { menu.put(item.code(), item); }

    public void subscribe(OrderListener listener) { listeners.add(listener); }

    public MenuItem item(String code) {
        MenuItem found = menu.get(code);
        if (found == null) throw new IllegalArgumentException("no menu item " + code);
        return found;
    }

    public DiningTable table(String id) {
        DiningTable found = tables.get(id);
        if (found == null) throw new IllegalArgumentException("no table " + id);
        return found;
    }

    /** Availability for walk-ins: the receptionist's question, answered in one line. */
    public List<String> freeTables(int partySize) {
        List<String> free = new ArrayList<>();
        for (DiningTable t : tables.values()) {
            if (t.state() == TableState.FREE && t.capacity() >= partySize) free.add(t.id());
        }
        return free;
    }

    public void reserve(String tableId, String guestName) {
        table(tableId).reserve(guestName);
    }

    public void seat(String tableId, int partySize, String guestName) {
        table(tableId).seat(partySize, guestName);
    }

    /** An order belongs to a seated party, so the table must be SEATED. */
    public Order openOrder(String tableId, int partySize) {
        DiningTable t = table(tableId);
        if (t.state() != TableState.SEATED) {
            throw new IllegalStateException("cannot open an order on " + tableId + ": it is " + t.state());
        }
        if (openOrders.containsKey(tableId)) {
            throw new IllegalStateException(tableId + " already has an open order");
        }
        Order order = new Order("ORD-" + String.format("%03d", nextOrderId++), tableId, partySize);
        listeners.forEach(order::subscribe);
        openOrders.put(tableId, order);
        return order;
    }

    public Optional<Order> orderAt(String tableId) {
        return Optional.ofNullable(openOrders.get(tableId));
    }

    /**
     * Settle then clear the table. Note the order: the order is closed first,
     * and only then does the table go back to FREE. Free the table first and a
     * walk-in gets seated on top of an unpaid bill.
     */
    public Bill closeOut(String tableId) {
        Order order = openOrders.get(tableId);
        if (order == null) throw new IllegalStateException("no open order at " + tableId);
        Bill bill = Bill.of(order);
        order.settle();
        openOrders.remove(tableId);
        table(tableId).free();
        return bill;
    }

    public void printFloor() {
        StringBuilder sb = new StringBuilder("  floor: ");
        for (DiningTable t : tables.values()) sb.append(t).append("  ");
        System.out.println(sb.toString().stripTrailing());
    }
}
