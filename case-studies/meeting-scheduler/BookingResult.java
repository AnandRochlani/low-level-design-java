/**
 * The answer to "can I have this room at this time?" — a booking or a reason, never null,
 * never a boolean that loses the reason.
 */
public sealed interface BookingResult {

    record Booked(Meeting meeting) implements BookingResult {}

    record Rejected(String reason) implements BookingResult {}
}
