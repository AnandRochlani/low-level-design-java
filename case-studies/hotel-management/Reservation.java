/**
 * A promise: this guest will have SOME room of this type for these nights.
 * `assignedRoom` is null until check-in - that null is the whole design.
 */
public class Reservation {

    private final String id;
    private final String guestId;
    private final String roomTypeCode;
    private final String groupId;          // null unless part of an all-or-nothing block
    private DateRange stay;
    private int totalInPaise;
    private ReservationStatus status = ReservationStatus.CONFIRMED;
    private String assignedRoom;           // null until check-in

    public Reservation(String id, String guestId, String roomTypeCode, DateRange stay,
                       int totalInPaise, String groupId) {
        this.id = id;
        this.guestId = guestId;
        this.roomTypeCode = roomTypeCode;
        this.stay = stay;
        this.totalInPaise = totalInPaise;
        this.groupId = groupId;
    }

    /** True while this reservation is still consuming a room of its type. */
    public boolean holdsInventory() {
        return status == ReservationStatus.CONFIRMED || status == ReservationStatus.CHECKED_IN;
    }

    void checkIn(String roomNumber) {
        this.assignedRoom = roomNumber;
        this.status = ReservationStatus.CHECKED_IN;
    }

    void checkOut(DateRange actualStay, int newTotalInPaise) {
        this.stay = actualStay;
        this.totalInPaise = newTotalInPaise;
        this.status = ReservationStatus.CHECKED_OUT;
    }

    void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public String id() { return id; }
    public String guestId() { return guestId; }
    public String roomTypeCode() { return roomTypeCode; }
    public String groupId() { return groupId; }
    public DateRange stay() { return stay; }
    public ReservationStatus status() { return status; }
    public String assignedRoom() { return assignedRoom == null ? "unassigned" : assignedRoom; }
    public int totalInPaise() { return totalInPaise; }
    public String totalLabel() { return "Rs." + (totalInPaise / 100); }
}
