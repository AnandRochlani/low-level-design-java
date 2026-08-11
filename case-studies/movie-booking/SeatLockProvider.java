import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The heart of this design. One atomic operation decides the winner of a seat race.
 * A clock is injected so the demo can simulate expiry without sleeping.
 */
public class SeatLockProvider {

    private final Map<String, SeatLock> locks = new ConcurrentHashMap<>();
    private final long holdMillis;

    public SeatLockProvider(long holdMillis) {
        this.holdMillis = holdMillis;
    }

    /** Returns true only for the caller that actually acquired the lock. */
    public boolean tryLock(String seatId, String userId, long now) {
        SeatLock attempt = new SeatLock(seatId, userId, now + holdMillis);

        // compute() runs atomically for this key - no check-then-act gap.
        SeatLock winner = locks.compute(seatId, (id, existing) -> {
            if (existing == null || existing.isExpiredAt(now)) {
                return attempt;
            }
            return existing;
        });

        return winner == attempt;
    }

    public void release(String seatId) {
        locks.remove(seatId);
    }

    public boolean isLocked(String seatId, long now) {
        SeatLock lock = locks.get(seatId);
        return lock != null && !lock.isExpiredAt(now);
    }

    /** True only if THIS user currently holds a live lock on the seat. */
    public boolean isHeldBy(String seatId, String userId, long now) {
        SeatLock lock = locks.get(seatId);
        return lock != null && !lock.isExpiredAt(now) && lock.userId().equals(userId);
    }

    public String holderOf(String seatId) {
        SeatLock lock = locks.get(seatId);
        return lock == null ? "none" : lock.userId();
    }
}
