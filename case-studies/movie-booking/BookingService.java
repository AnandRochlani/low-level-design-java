import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingService {

    private final SeatLockProvider lockProvider;
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, String> soldSeats = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger(1000);

    public BookingService(SeatLockProvider lockProvider) {
        this.lockProvider = lockProvider;
    }

    /** Returns a Booking, or null if the seat could not be held. */
    public Booking hold(Show show, String seatId, String userId, long now) {
        if (soldSeats.containsKey(seatId)) {
            return null;
        }
        if (!lockProvider.tryLock(seatId, userId, now)) {
            return null;
        }
        Seat seat = show.seat(seatId);
        Booking booking = new Booking("BK-" + counter.incrementAndGet(), userId, seatId, seat.priceInPaise());
        bookings.put(booking.id(), booking);
        return booking;
    }

    public boolean pay(Booking booking, long now) {
        if (booking == null) {
            return false;
        }
        // Not "is the seat locked" - "is it locked BY THIS USER". The difference is a real bug.
        if (!lockProvider.isHeldBy(booking.seatId(), booking.userId(), now)) {
            booking.expire();
            return false;
        }
        booking.confirm();
        soldSeats.put(booking.seatId(), booking.userId());
        lockProvider.release(booking.seatId());
        return true;
    }

    public boolean isSold(String seatId) {
        return soldSeats.containsKey(seatId);
    }
}
