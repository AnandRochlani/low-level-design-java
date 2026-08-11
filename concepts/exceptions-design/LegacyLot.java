import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The two anti-patterns, side by side:
 *   park()       returns an error CODE  -> nothing forces the caller to look at it
 *   findTicket() returns null           -> the crash happens far from the cause
 */
public class LegacyLot {

    public static final int OK = 0;
    public static final int ERR_FULL = -1;
    public static final int ERR_OVERSIZE = -2;

    private final int capacity;
    private final Map<String, Ticket> issued = new LinkedHashMap<>();
    private int counter = 0;

    public LegacyLot(int capacity) {
        this.capacity = capacity;
    }

    public int park(Vehicle vehicle) {
        if (!vehicle.size().equals("SMALL")) {
            return ERR_OVERSIZE;
        }
        if (issued.size() >= capacity) {
            return ERR_FULL;
        }
        Ticket ticket = new Ticket("L-" + (++counter), vehicle, issued.size() + 1);
        issued.put(ticket.id(), ticket);
        return OK;
    }

    public Ticket findTicket(String id) {
        return issued.get(id);
    }

    public int occupied() {
        return issued.size();
    }
}
