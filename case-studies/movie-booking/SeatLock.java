/** A temporary hold on a seat. Not a booking - a promise that expires. */
public record SeatLock(String seatId, String userId, long expiresAtMillis) {

    public boolean isExpiredAt(long now) {
        return now >= expiresAtMillis;
    }
}
