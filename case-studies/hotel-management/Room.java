/**
 * A physical room. It has a number, a floor and a housekeeping status.
 * It has NO guest and NO dates - a room does not know who is staying in it,
 * because the reservation is against the TYPE, not against this object.
 */
public class Room {

    public enum Status { READY, OCCUPIED, DIRTY }

    private final String number;
    private final String typeCode;
    private final int floor;
    private Status status = Status.READY;

    public Room(String number, String typeCode, int floor) {
        this.number = number;
        this.typeCode = typeCode;
        this.floor = floor;
    }

    public String number() { return number; }
    public String typeCode() { return typeCode; }
    public int floor() { return floor; }
    public Status status() { return status; }

    // Package-private: only the reservation service and housekeeping move a room's status.
    void occupy() {
        if (status != Status.READY) {
            throw new IllegalStateException(number + " is " + status + ", cannot occupy");
        }
        status = Status.OCCUPIED;
    }

    void vacate() { status = Status.DIRTY; }

    void markReady() { status = Status.READY; }

    @Override
    public String toString() {
        return number + "(" + typeCode + "," + status + ")";
    }
}
