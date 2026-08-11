/**
 * A full lot is a normal Tuesday, and the caller has a real alternative
 * (send the car to the next lot). The compiler forces them to decide.
 * The exception carries the data the caller needs — it is not just a string.
 */
public final class LotFullException extends ParkingException {

    private final String size;
    private final int capacity;

    public LotFullException(String size, int capacity) {
        super("no free " + size + " slot (capacity " + capacity + ")");
        this.size = size;
        this.capacity = capacity;
    }

    public String size() {
        return size;
    }

    public int capacity() {
        return capacity;
    }
}
