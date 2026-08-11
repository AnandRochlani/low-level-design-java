/**
 * A physical table in one branch.
 *
 * Note what is NOT here: no `bill`, no `total`, no `List<MenuItem> ordered`.
 * A table is furniture. It knows whether someone is sitting at it and nothing
 * about money. Every follow-up in the debrief (split bills, merging tables)
 * breaks the moment you put a total on this class.
 */
public final class DiningTable {

    private final String id;
    private final int capacity;
    private TableState state = TableState.FREE;
    private String reservedFor;   // null unless RESERVED

    public DiningTable(String id, int capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    public String id() { return id; }
    public int capacity() { return capacity; }
    public TableState state() { return state; }
    public String reservedFor() { return reservedFor; }

    /** Package-private: only the Restaurant moves a table between states. */
    void reserve(String guestName) {
        require(state == TableState.FREE, "cannot reserve " + id + ": it is " + state);
        this.state = TableState.RESERVED;
        this.reservedFor = guestName;
    }

    void seat(int partySize, String guestName) {
        require(state != TableState.SEATED, "cannot seat " + id + ": it is already SEATED");
        require(partySize <= capacity,
                "cannot seat " + partySize + " at " + id + ": capacity is " + capacity);
        if (state == TableState.RESERVED && !reservedFor.equals(guestName)) {
            throw new IllegalStateException(
                    "cannot seat " + guestName + " at " + id + ": held for " + reservedFor);
        }
        this.state = TableState.SEATED;
        this.reservedFor = null;
    }

    void free() {
        this.state = TableState.FREE;
        this.reservedFor = null;
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }

    @Override
    public String toString() {
        return id + "[" + capacity + "p " + state + (reservedFor == null ? "" : " -> " + reservedFor) + "]";
    }
}

/** Free, held for a reservation, or occupied. Three values, not two booleans. */
enum TableState { FREE, RESERVED, SEATED }
