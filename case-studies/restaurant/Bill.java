import java.util.ArrayList;
import java.util.List;

/**
 * A PROJECTION over an order, not a stored total.
 *
 * Bill.of(order) is a pure function: same order, same bill. Nothing writes a
 * total back onto the Order, the DiningTable or anything else -- so a comp, a
 * return or a late dessert cannot leave a stale number lying around. You pay
 * for that with a recomputation that costs one pass over a handful of lines.
 */
public record Bill(String orderId,
                   String tableId,
                   List<Charge> charges,
                   int subtotalPaise,
                   int servicePaise,
                   int taxPaise,
                   int totalPaise) {

    private static final int SERVICE_PERCENT = 10;   // service charge
    private static final int TAX_PERCENT = 5;        // GST on food

    public static Bill of(Order order) {
        List<Charge> charges = new ArrayList<>();
        int subtotal = 0;
        for (OrderLine line : order.lines()) {
            int amount = line.chargeablePaise();
            charges.add(new Charge(line.id(), line.seat(), line.qty(), line.item().name(),
                                   line.listPricePaise(), amount, line.state(), line.note()));
            subtotal += amount;
        }
        int service = percent(subtotal, SERVICE_PERCENT);
        int tax = percent(subtotal + service, TAX_PERCENT);
        return new Bill(order.id(), order.tableId(), List.copyOf(charges),
                        subtotal, service, tax, subtotal + service + tax);
    }

    /** Round half up, in integer paise. Never a double for money. */
    static int percent(int basePaise, int pct) {
        return (int) ((basePaise * (long) pct + 50) / 100);
    }

    public void print() {
        System.out.println("  ---- BILL " + orderId + "  table " + tableId + " ----");
        for (Charge c : charges) {
            String tail = switch (c.state()) {
                case COMPED   -> "   COMPED (" + c.note() + ")";
                case RETURNED -> "   RETURNED (" + c.note() + ")";
                default       -> "";
            };
            System.out.printf("   #%-2d  s%d  %2dx %-18s%10s%s%n",
                    c.lineId(), c.seat(), c.qty(), c.name(), rupees(c.chargedPaise()), tail);
        }
        System.out.printf("   %-31s%10s%n", "subtotal", rupees(subtotalPaise));
        System.out.printf("   %-31s%10s%n", "service charge 10%", rupees(servicePaise));
        System.out.printf("   %-31s%10s%n", "GST 5%", rupees(taxPaise));
        System.out.printf("   %-31s%10s%n", "TOTAL", rupees(totalPaise));
    }

    public static String rupees(int paise) {
        return String.format("Rs.%d.%02d", paise / 100, Math.abs(paise % 100));
    }

    /** One printed line of the bill. Snapshot of an OrderLine at billing time. */
    public record Charge(int lineId, int seat, int qty, String name,
                         int listPaise, int chargedPaise, LineState state, String note) { }
}
