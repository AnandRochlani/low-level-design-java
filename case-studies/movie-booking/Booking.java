public class Booking {

    private final String id;
    private final String userId;
    private final String seatId;
    private final int amountInPaise;
    private BookingStatus status = BookingStatus.PENDING_PAYMENT;

    public Booking(String id, String userId, String seatId, int amountInPaise) {
        this.id = id;
        this.userId = userId;
        this.seatId = seatId;
        this.amountInPaise = amountInPaise;
    }

    public void confirm() {
        this.status = BookingStatus.CONFIRMED;
    }

    public void expire() {
        this.status = BookingStatus.EXPIRED;
    }

    public String id() { return id; }
    public String userId() { return userId; }
    public String seatId() { return seatId; }
    public BookingStatus status() { return status; }
    public String amountLabel() { return "Rs." + (amountInPaise / 100); }
}
