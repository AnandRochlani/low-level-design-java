/**
 * One line of a live order: what, how many, and WHICH SEAT asked for it.
 *
 * Not a record, because a line has a lifetime -- it is placed, fired, served,
 * and may end up comped or returned. That lifetime is exactly what makes an
 * order a living object instead of a shopping cart.
 */
public final class OrderLine {

    private final int id;
    private final MenuItem item;
    private final int qty;
    private final int seat;

    private LineState state = LineState.PLACED;
    private String note = "";

    OrderLine(int id, MenuItem item, int qty, int seat) {
        this.id = id;
        this.item = item;
        this.qty = qty;
        this.seat = seat;
    }

    public int id() { return id; }
    public MenuItem item() { return item; }
    public int qty() { return qty; }
    public int seat() { return seat; }
    public LineState state() { return state; }
    public String note() { return note; }

    /**
     * The one method the bill cares about. A comped or returned line still
     * exists, still shows on the printout, and charges nothing. We never delete
     * a line -- deleting it destroys the audit trail the manager needs.
     */
    public int chargeablePaise() {
        return switch (state) {
            case COMPED, RETURNED -> 0;
            case PLACED, FIRED, SERVED -> item.pricePaise() * qty;
        };
    }

    public int listPricePaise() { return item.pricePaise() * qty; }

    /* ---- package-private transitions: only Order moves a line ---- */

    void markFired()  { this.state = LineState.FIRED; }
    void markServed() { this.state = LineState.SERVED; }

    void comp(String reason) {
        this.state = LineState.COMPED;
        this.note = reason;
    }

    void giveBack(String reason) {
        this.state = LineState.RETURNED;
        this.note = reason;
    }

    @Override
    public String toString() {
        return "#" + id + " s" + seat + " " + qty + "x " + item.describe();
    }
}

enum LineState { PLACED, FIRED, SERVED, COMPED, RETURNED }
