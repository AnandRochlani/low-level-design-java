import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The whole system. One rule runs it:
 *   availability = total rooms of the type  -  the BUSIEST single night in the range.
 */
public class ReservationService {

    private final Hotel hotel;
    private final RatePlan ratePlan;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final AtomicInteger counter = new AtomicInteger(500);
    private final AtomicInteger groupCounter = new AtomicInteger(10);

    public ReservationService(Hotel hotel, RatePlan ratePlan) {
        this.hotel = hotel;
        this.ratePlan = ratePlan;
    }

    // ---------- availability ----------

    /** How many reservations of this type are sleeping here on this one night. */
    public int occupiedOn(String typeCode, LocalDate night) {
        int count = 0;
        for (Reservation r : reservations.values()) {
            if (r.holdsInventory() && r.roomTypeCode().equals(typeCode) && r.stay().covers(night)) {
                count++;
            }
        }
        return count;
    }

    /** THE method. Peak night, not total reservations. */
    public int availableCount(String typeCode, DateRange stay) {
        int total = hotel.roomsOfType(typeCode).size();
        int peak = 0;
        for (LocalDate night : stay.nights()) {
            peak = Math.max(peak, occupiedOn(typeCode, night));
        }
        return total - peak;
    }

    /**
     * The wrong one, kept on purpose. Counts every reservation that TOUCHES the range,
     * which double-counts two back-to-back stays that could share one room.
     * Returns a false "sold out".
     */
    public int naiveAvailableCount(String typeCode, DateRange stay) {
        int total = hotel.roomsOfType(typeCode).size();
        int touching = 0;
        for (Reservation r : reservations.values()) {
            if (r.holdsInventory() && r.roomTypeCode().equals(typeCode) && r.stay().overlaps(stay)) {
                touching++;
            }
        }
        return total - touching;
    }

    public int quote(String typeCode, DateRange stay) {
        return ratePlan.quoteInPaise(hotel.type(typeCode), stay);
    }

    // ---------- booking ----------

    /** Empty means no inventory. No room is picked here - that is the point. */
    public Optional<Reservation> reserve(String guestId, String typeCode, DateRange stay) {
        return reserve(guestId, typeCode, stay, null);
    }

    private Optional<Reservation> reserve(String guestId, String typeCode, DateRange stay, String groupId) {
        if (availableCount(typeCode, stay) <= 0) {
            return Optional.empty();
        }
        int total = quote(typeCode, stay);
        Reservation r = new Reservation("RS-" + counter.incrementAndGet(), guestId, typeCode, stay, total, groupId);
        reservations.put(r.id(), r);
        return Optional.of(r);
    }

    /**
     * All-or-nothing, same rule as a multi-seat cinema booking: check capacity ONCE
     * for the whole block, then write. Never book four and apologise for the fifth.
     */
    public List<Reservation> reserveGroup(String guestId, String typeCode, DateRange stay, int roomsWanted) {
        if (availableCount(typeCode, stay) < roomsWanted) {
            return List.of();
        }
        String groupId = "GRP-" + groupCounter.incrementAndGet();
        List<Reservation> block = new ArrayList<>();
        for (int i = 0; i < roomsWanted; i++) {
            block.add(reserve(guestId, typeCode, stay, groupId).orElseThrow());
        }
        return List.copyOf(block);
    }

    public boolean cancel(String reservationId) {
        Reservation r = reservations.get(reservationId);
        if (r == null || r.status() != ReservationStatus.CONFIRMED) {
            return false;
        }
        r.cancel();
        return true;
    }

    // ---------- stay ----------

    /** The physical room is chosen HERE, at the desk, not months earlier at booking. */
    public Optional<Room> checkIn(String reservationId) {
        Reservation r = reservations.get(reservationId);
        if (r == null || r.status() != ReservationStatus.CONFIRMED) {
            return Optional.empty();
        }
        List<Room> ready = hotel.readyRoomsOfType(r.roomTypeCode());
        if (ready.isEmpty()) {
            return Optional.empty();       // sold, but nothing physically clean
        }
        Room room = ready.get(0);
        room.occupy();
        r.checkIn(room.number());
        return Optional.of(room);
    }

    /** Early departure: re-price for nights actually slept, and give the nights back. */
    public int checkOut(String reservationId, LocalDate actualDeparture) {
        Reservation r = reservations.get(reservationId);
        if (r == null || r.status() != ReservationStatus.CHECKED_IN) {
            return -1;
        }
        DateRange actual = r.stay().endingOn(actualDeparture);
        int newTotal = ratePlan.quoteInPaise(hotel.type(r.roomTypeCode()), actual);
        hotel.room(r.assignedRoom()).vacate();
        r.checkOut(actual, newTotal);
        return newTotal;
    }

    public void housekeepingDone(String roomNumber) {
        hotel.room(roomNumber).markReady();
    }

    public Reservation reservation(String id) { return reservations.get(id); }
}
