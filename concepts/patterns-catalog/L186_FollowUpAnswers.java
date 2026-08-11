// Lesson 186 — The follow-up question bank
// Section 17 · Interview finish
// The two-line answer to "what if it crashes mid-way?" and "what if two
// users book the same seat?" — an idempotency key plus one atomic claim.
// Run: java L186Demo

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class SeatBookingService {

    private final Map<String, String> confirmedByRequest = new ConcurrentHashMap<>();
    private final Map<String, String> holderBySeat = new ConcurrentHashMap<>();

    String book(String requestId, String seatId, String userId) {

        String already = confirmedByRequest.get(requestId);
        if (already != null) {
            return already;                                  // retry -> same answer
        }

        String winner = holderBySeat.putIfAbsent(seatId, userId);
        if (winner != null) {
            throw new IllegalStateException("seat " + seatId + " already held by " + winner);
        }

        String bookingId = "BK-" + seatId + "-" + userId;
        confirmedByRequest.put(requestId, bookingId);
        return bookingId;
    }
}

class L186Demo {

    public static void main(String[] args) {
        SeatBookingService service = new SeatBookingService();

        System.out.println("first  : " + service.book("req-1", "A14", "asha"));
        System.out.println("retry  : " + service.book("req-1", "A14", "asha"));

        try {
            service.book("req-2", "A14", "ravi");
        } catch (IllegalStateException e) {
            System.out.println("second : rejected — " + e.getMessage());
        }
    }
}
