import java.util.List;

/**
 * Observer. The order announces that a course was fired; it does not know or
 * care who is listening. Add a printer, a display, an SMS -- Order never changes.
 */
public interface OrderListener {
    void courseFired(KitchenTicket ticket);
}

/** What actually gets torn off and clipped to the pass. */
record KitchenTicket(int seq, String orderId, String tableId, Course course, List<OrderLine> items) { }

/** The screen above the pass. */
final class KitchenDisplay implements OrderListener {

    private final String station;

    KitchenDisplay(String station) { this.station = station; }

    @Override
    public void courseFired(KitchenTicket t) {
        System.out.println("  [KITCHEN/" + station + "] ticket #" + t.seq()
                + "  table " + t.tableId() + "  " + t.course());
        for (OrderLine line : t.items()) {
            System.out.println("        " + line.qty() + "x " + line.item().name()
                    + "   (seat " + line.seat() + ")");
        }
    }
}

/** The server's handheld. Same event, completely different reaction. */
final class ServerHandheld implements OrderListener {

    private final String serverName;

    ServerHandheld(String serverName) { this.serverName = serverName; }

    @Override
    public void courseFired(KitchenTicket t) {
        int n = t.items().size();
        System.out.println("  [PAGER/" + serverName + "] " + t.course()
                + " fired for table " + t.tableId() + " (" + n + (n == 1 ? " line)" : " lines)"));
    }
}
