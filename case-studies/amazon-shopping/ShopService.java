import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The one class allowed to move an order, because every move drags stock or
 * money along with it:
 *
 *   checkout  freeze prices   + reserve units
 *   pay       PLACED -> PAID  + confirm the reservation
 *   cancel    -> CANCELLED    + release units (or restock + refund)
 *   return    -> RETURNED     + restock + refund
 *
 * Nothing else in the system may call Order.moveTo.
 */
public final class ShopService {

    /** How long a checkout may hold units before the shelf takes them back. */
    public static final long HOLD_SECONDS = 90;

    private final Catalog catalog;
    private final Inventory inventory;
    private final PaymentGateway gateway;
    private final LinkedHashMap<String, Order> orders = new LinkedHashMap<>();
    private final LinkedHashMap<String, String> reservationToOrder = new LinkedHashMap<>();
    private final AtomicInteger orderSeq = new AtomicInteger(1000);

    public ShopService(Catalog catalog, Inventory inventory, PaymentGateway gateway) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.gateway = gateway;
    }

    public PaymentGateway gateway() {
        return gateway;
    }

    public Order order(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("no such order: " + orderId);
        }
        return order;
    }

    /**
     * The transformation. A cart goes in; an order comes out — or nothing does.
     * Prices are frozen BEFORE units are reserved, and if the reservation fails
     * no order exists at all.
     */
    public Optional<Order> checkout(Cart cart, String shippingAddress, long nowSeconds) {
        if (cart.isEmpty()) {
            return Optional.empty();
        }
        List<OrderLine> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> line : cart.lines().entrySet()) {
            Product product = catalog.get(line.getKey());
            lines.add(new OrderLine(product.id(), product.title(), product.priceInPaise(), line.getValue()));
        }
        Optional<Reservation> reservation =
                inventory.reserve(cart.lines(), nowSeconds + HOLD_SECONDS);
        if (reservation.isEmpty()) {
            return Optional.empty();
        }
        Order order = new Order("A-" + orderSeq.incrementAndGet(), cart.customerId(),
                shippingAddress, lines, reservation.get().id());
        synchronized (orders) {
            orders.put(order.id(), order);
            reservationToOrder.put(reservation.get().id(), order.id());
        }
        cart.clear();
        return Optional.of(order);
    }

    public PaymentGateway.Result pay(String orderId) {
        Order order = order(orderId);
        PaymentGateway.Result result = gateway.charge(orderId, order.totalInPaise());
        if (result.approved()) {
            order.moveTo(OrderState.PAID, Trigger.GATEWAY);
            inventory.confirm(order.reservationId());
            reservationToOrder.remove(order.reservationId());
        }
        return result;
    }

    public void ship(String orderId) {
        order(orderId).moveTo(OrderState.SHIPPED, Trigger.WAREHOUSE);
    }

    public void deliver(String orderId) {
        order(orderId).moveTo(OrderState.DELIVERED, Trigger.COURIER);
    }

    /** Cancelling before payment releases the hold; after payment it also refunds. */
    public void cancel(String orderId, Trigger by) {
        Order order = order(orderId);
        OrderState before = order.state();
        order.moveTo(OrderState.CANCELLED, by);
        if (before == OrderState.PLACED) {
            inventory.release(order.reservationId());
            reservationToOrder.remove(order.reservationId());
        } else {
            for (OrderLine line : order.lines()) {
                inventory.restock(line.productId(), line.quantity());
            }
            gateway.refund(orderId, order.totalInPaise());
        }
    }

    /** A return is a state, not a deletion. The money goes back and so do the units. */
    public PaymentGateway.Result returnOrder(String orderId) {
        Order order = order(orderId);
        order.moveTo(OrderState.RETURNED, Trigger.CUSTOMER);
        for (OrderLine line : order.lines()) {
            inventory.restock(line.productId(), line.quantity());
        }
        return gateway.refund(orderId, order.totalInPaise());
    }

    /**
     * The timeout half of reserve-then-confirm. Nobody paid, so the units go
     * back on the shelf and the abandoned order is cancelled BY THE SYSTEM —
     * which is why SYSTEM is in the transition table next to CUSTOMER.
     */
    public List<String> sweepExpiredCheckouts(long nowSeconds) {
        List<String> cancelled = new ArrayList<>();
        for (String reservationId : inventory.expiredReservationIds(nowSeconds)) {
            String orderId = reservationToOrder.get(reservationId);
            inventory.release(reservationId);
            reservationToOrder.remove(reservationId);
            if (orderId != null) {
                order(orderId).moveTo(OrderState.CANCELLED, Trigger.SYSTEM);
                cancelled.add(orderId);
            }
        }
        return cancelled;
    }
}
