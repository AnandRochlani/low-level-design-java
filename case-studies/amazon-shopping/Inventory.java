import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** One physical unit sitting on one shelf in one warehouse. */
record InventoryItem(String unitId, String productId, String warehouse) {
    @Override
    public String toString() {
        return unitId;
    }
}

/** A hold on specific units, with an expiry. Not a sale. */
final class Reservation {

    private final String id;
    private final LinkedHashMap<String, List<InventoryItem>> heldUnits;
    private final long expiresAtSeconds;

    Reservation(String id, LinkedHashMap<String, List<InventoryItem>> heldUnits, long expiresAtSeconds) {
        this.id = id;
        this.heldUnits = heldUnits;
        this.expiresAtSeconds = expiresAtSeconds;
    }

    String id() {
        return id;
    }

    long expiresAtSeconds() {
        return expiresAtSeconds;
    }

    Map<String, List<InventoryItem>> heldUnits() {
        return heldUnits;
    }

    String describe() {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, List<InventoryItem>> entry : heldUnits.entrySet()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(entry.getKey()).append(" x").append(entry.getValue().size())
                    .append(" ").append(entry.getValue());
        }
        return text.toString();
    }
}

/**
 * Physical units, and holds on them.
 *
 * reserve() is the only place two checkouts can collide, so reserve() is the
 * only thing that is synchronized. It is also all-or-nothing: a three-line
 * order that can only be half-filled reserves nothing at all.
 */
public final class Inventory {

    private final LinkedHashMap<String, List<InventoryItem>> available = new LinkedHashMap<>();
    private final LinkedHashMap<String, Reservation> reservations = new LinkedHashMap<>();
    private int reservationSeq = 0;
    private int returnedUnitSeq = 0;

    public void stock(String productId, String warehouse, int units) {
        List<InventoryItem> pool = available.computeIfAbsent(productId, key -> new ArrayList<>());
        for (int i = 1; i <= units; i++) {
            pool.add(new InventoryItem(productId + "/" + warehouse + "/" + i, productId, warehouse));
        }
    }

    public int availableUnits(String productId) {
        return available.getOrDefault(productId, List.of()).size();
    }

    /** All-or-nothing. Empty means "not enough units", which is an answer, not an error. */
    public synchronized Optional<Reservation> reserve(Map<String, Integer> wanted, long expiresAtSeconds) {
        for (Map.Entry<String, Integer> line : wanted.entrySet()) {
            if (availableUnits(line.getKey()) < line.getValue()) {
                return Optional.empty();
            }
        }
        LinkedHashMap<String, List<InventoryItem>> held = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> line : wanted.entrySet()) {
            List<InventoryItem> pool = available.get(line.getKey());
            List<InventoryItem> taken = new ArrayList<>();
            for (int i = 0; i < line.getValue(); i++) {
                taken.add(pool.remove(0));
            }
            held.put(line.getKey(), taken);
        }
        Reservation reservation = new Reservation("RSV-" + (++reservationSeq), held, expiresAtSeconds);
        reservations.put(reservation.id(), reservation);
        return Optional.of(reservation);
    }

    /** Payment cleared: the units leave the warehouse for good. */
    public synchronized void confirm(String reservationId) {
        require(reservationId);
        reservations.remove(reservationId);
    }

    /** Checkout died: the units go back on the shelf. */
    public synchronized void release(String reservationId) {
        Reservation reservation = require(reservationId);
        for (Map.Entry<String, List<InventoryItem>> entry : reservation.heldUnits().entrySet()) {
            available.computeIfAbsent(entry.getKey(), key -> new ArrayList<>()).addAll(entry.getValue());
        }
        reservations.remove(reservationId);
    }

    /** Ids of every hold whose clock has run out, oldest first. */
    public synchronized List<String> expiredReservationIds(long nowSeconds) {
        List<String> expired = new ArrayList<>();
        for (Reservation reservation : reservations.values()) {
            if (reservation.expiresAtSeconds() <= nowSeconds) {
                expired.add(reservation.id());
            }
        }
        return expired;
    }

    /** A returned unit is a NEW physical unit arriving at the returns warehouse. */
    public synchronized void restock(String productId, int units) {
        List<InventoryItem> pool = available.computeIfAbsent(productId, key -> new ArrayList<>());
        for (int i = 0; i < units; i++) {
            pool.add(new InventoryItem(productId + "/RET/" + (++returnedUnitSeq), productId, "RET"));
        }
    }

    public synchronized Reservation reservation(String reservationId) {
        return require(reservationId);
    }

    private Reservation require(String reservationId) {
        Reservation reservation = reservations.get(reservationId);
        if (reservation == null) {
            throw new IllegalStateException("no live reservation " + reservationId);
        }
        return reservation;
    }
}
