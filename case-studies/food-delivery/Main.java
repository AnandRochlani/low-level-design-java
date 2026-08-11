import java.util.List;
import java.util.Optional;

/**
 * Narrated demo: one three-sided marketplace, two independent acceptance gates,
 * and every way an order can die.
 *
 * Time is an int minute-of-day passed in by the caller, never System.now() --
 * so this file prints exactly the same thing on every machine, every run.
 */
public class Main {

    public static void main(String[] args) {
        // ---- the city ----
        Location indiranagar = new Location("Indiranagar", 0, 0);
        Location koramangala = new Location("Koramangala", 3, 1);
        Location hsr = new Location("HSR Layout", 6, 4);
        Location whitefield = new Location("Whitefield", 14, 3);

        Restaurant idli = new Restaurant("R1", "Anna Idli House", indiranagar, 12, 2)
                .add(new MenuItem("I1", "Ghee Podi Idli", 14000, true))
                .add(new MenuItem("I2", "Filter Coffee", 4000, true));
        Restaurant biryani = new Restaurant("R2", "Biryani Junction", koramangala, 25, 1)
                .add(new MenuItem("B1", "Hyderabadi Dum Biryani", 32000, false))
                .add(new MenuItem("B2", "Veg Biryani", 24000, true));
        Restaurant wok = new Restaurant("R3", "Wok This Way", hsr, 18, 3)
                .add(new MenuItem("W1", "Chilli Paneer", 26000, true))
                .add(new MenuItem("W2", "Hakka Noodles", 21000, true));
        Restaurant punjab = new Restaurant("R4", "Punjab Express", whitefield, 20, 2)
                .add(new MenuItem("P1", "Butter Chicken", 38000, false))
                .add(new MenuItem("P2", "Garlic Naan", 6000, true));

        Customer meera = new Customer("C1", "Meera", new Location("Indiranagar", 1, 1));
        Customer kabir = new Customer("C2", "Kabir", new Location("Koramangala", 4, 1));
        Customer rahul = new Customer("C3", "Rahul", new Location("Whitefield", 15, 3));

        DeliveryPartner iqbal = new DeliveryPartner("P1", "Iqbal", new Location("Indiranagar", 0, 1), true);
        DeliveryPartner sunita = new DeliveryPartner("P2", "Sunita", new Location("Koramangala", 3, 2), true);
        DeliveryPartner vikram = new DeliveryPartner("P3", "Vikram", new Location("HSR Layout", 6, 5), true);

        FoodDeliveryService app = new FoodDeliveryService(new NearestFreePartner(8));
        app.register(idli);
        app.register(biryani);
        app.register(wok);
        app.register(punjab);
        app.register(iqbal);
        app.register(sunita);
        app.register(vikram);

        System.out.println("Nibble | assignment=" + app.assignmentName());
        System.out.println();

        // ================= 1. BROWSE =================
        System.out.println("== 1. Meera browses, 5 km around " + meera.address() + " ==");
        for (Restaurant r : app.browse(meera.address(), 5)) {
            System.out.println("  " + Money.pad(r.name(), 20)
                    + r.location().kmTo(meera.address()) + " km   prep " + r.prepMinutes() + " min");
            for (MenuItem m : r.menu()) {
                System.out.println("      " + Money.pad(m.label(), 30) + Money.format(m.priceInPaise()));
            }
        }
        System.out.println();

        // ================= 2. HAPPY PATH =================
        System.out.println("== 2. happy path: place -> accept -> assign -> pick up -> deliver ==");
        Order o1 = app.placeOrder(meera, idli,
                List.of(new Order.Line(idli.item("I1"), 2), new Order.Line(idli.item("I2"), 1)), 1140);
        System.out.println("  " + o1.id() + "  " + o1.basket() + "  total " + Money.format(o1.totalInPaise())
                + "  status=" + o1.status());

        boolean accepted = app.restaurantDecides(o1, 1141);
        System.out.println("  gate 1 (restaurant): " + (accepted ? "ACCEPTED" : "REJECTED")
                + "   kitchen now " + idli.load());

        Optional<DeliveryPartner> rider = app.assignPartner(o1, 1142);
        System.out.println("  gate 2 (platform):   " + (rider.isPresent()
                ? "ASSIGNED to " + rider.get().name() + " ("
                  + rider.get().location().kmTo(idli.location()) + " km from kitchen)"
                : "no partner"));
        System.out.println("  ETA " + o1.etaMinutes() + " min -> " + Money.clock(1142 + o1.etaMinutes()));

        app.pickUp(o1, 1152);
        app.deliver(o1, 1158);
        System.out.println("  final status=" + o1.status() + "   kitchen now " + idli.load()
                + "   " + iqbal.name() + " is " + iqbal.status());
        printHistory(o1);

        // ================= 3. GATE 1 FAILS =================
        System.out.println("== 3. gate 1 fails: the kitchen is full ==");
        Order o2 = app.placeOrder(kabir, biryani,
                List.of(new Order.Line(biryani.item("B1"), 1)), 1145);
        app.restaurantDecides(o2, 1146);
        app.assignPartner(o2, 1146);
        System.out.println("  " + o2.id() + "  " + kabir.name() + " -> " + biryani.name()
                + "  status=" + o2.status() + "  partner=" + o2.partner()
                + "   kitchen " + biryani.load());

        Order o3 = app.placeOrder(meera, biryani,
                List.of(new Order.Line(biryani.item("B2"), 2)), 1150);
        boolean ok3 = app.restaurantDecides(o3, 1150);
        System.out.println("  " + o3.id() + "  " + meera.name() + " -> " + biryani.name()
                + "  gate 1: " + (ok3 ? "ACCEPTED" : "REJECTED - " + biryani.refusalReason()));
        System.out.println("  status=" + o3.status() + "  refund " + Money.format(o3.totalInPaise())
                + "  (no partner was ever looked for)");
        System.out.println();

        // ================= 4. GATE 2 FAILS =================
        System.out.println("== 4. gate 2 fails: restaurant said yes, nobody can carry it ==");
        Order o4 = app.placeOrder(rahul, punjab,
                List.of(new Order.Line(punjab.item("P1"), 1), new Order.Line(punjab.item("P2"), 2)), 1200);
        boolean ok4 = app.restaurantDecides(o4, 1201);
        System.out.println("  " + o4.id() + "  gate 1: " + (ok4 ? "ACCEPTED" : "REJECTED")
                + "   kitchen " + punjab.load());
        Optional<DeliveryPartner> none = app.assignPartner(o4, 1202);
        System.out.println("  gate 2: " + (none.isPresent() ? none.get().name() : "NO PARTNER within 8 km"));
        for (DeliveryPartner p : app.partners()) {
            System.out.println("      " + Money.pad(p.name(), 8) + Money.pad(p.status(), 22)
                    + p.location().kmTo(punjab.location()) + " km from the kitchen");
        }
        System.out.println("  status=" + o4.status() + "   kitchen rolled back to " + punjab.load()
                + "   refund " + Money.format(o4.totalInPaise()));
        printHistory(o4);

        // ================= 5. CANCEL AFTER ACCEPTANCE =================
        System.out.println("== 5. cancellation AFTER the kitchen started ==");
        Order o5 = app.placeOrder(meera, wok,
                List.of(new Order.Line(wok.item("W1"), 1), new Order.Line(wok.item("W2"), 1)), 1210);
        app.restaurantDecides(o5, 1211);
        Optional<DeliveryPartner> r5 = app.assignPartner(o5, 1212);
        System.out.println("  " + o5.id() + "  total " + Money.format(o5.totalInPaise())
                + "   status=" + o5.status() + "   partner=" + r5.map(DeliveryPartner::name).orElse("-")
                + "   kitchen " + wok.load());
        FoodDeliveryService.Cancellation out = app.cancel(o5, 1215);
        System.out.println("  Meera cancels at 20:15");
        System.out.println("  fee " + Money.format(out.feeInPaise())
                + " kept (food was cooking)   refund " + Money.format(out.refundInPaise()));
        System.out.println("  status=" + o5.status() + "   kitchen rolled back to " + wok.load()
                + "   " + vikram.name() + " is " + vikram.status());
        printHistory(o5);

        // ================= 6. WHO OWNS THE TRANSITION =================
        System.out.println("== 6. the table refuses the wrong party ==");
        Order o6 = app.placeOrder(meera, idli, List.of(new Order.Line(idli.item("I2"), 3)), 1220);
        attempt("partner tries to accept for the restaurant",
                () -> o6.moveTo(OrderStatus.ACCEPTED, Order.Party.PARTNER, 1221));
        attempt("customer tries to accept their own order",
                () -> o6.moveTo(OrderStatus.ACCEPTED, Order.Party.CUSTOMER, 1221));
        attempt("partner tries to skip straight to pick-up",
                () -> o6.moveTo(OrderStatus.PICKED_UP, Order.Party.PARTNER, 1221));
        attempt("customer cancels while still PLACED",
                () -> o6.moveTo(OrderStatus.CANCELLED, Order.Party.CUSTOMER, 1221));
        System.out.println("  " + o6.id() + " status=" + o6.status()
                + "   cancellation fee " + Money.format(o6.cancellationFeeInPaise()));
        attempt("customer cancels a second time",
                () -> o6.moveTo(OrderStatus.CANCELLED, Order.Party.CUSTOMER, 1222));
        attempt("partner delivers the order from scenario 2 again",
                () -> o1.moveTo(OrderStatus.DELIVERED, Order.Party.PARTNER, 1225));
        System.out.println();

        // ================= 7. BOARD =================
        System.out.println("== 7. the board ==");
        for (Order o : List.of(o1, o2, o3, o4, o5, o6)) {
            System.out.println("  " + o.id() + "  " + Money.pad(o.customer().name(), 7)
                    + Money.pad(o.restaurant().name(), 20) + Money.pad(o.status().toString(), 12)
                    + Money.pad(o.partner() == null ? "-" : o.partner().name(), 8)
                    + Money.format(o.totalInPaise()));
        }
    }

    private static void printHistory(Order o) {
        System.out.println("  audit trail for " + o.id() + ":");
        for (String line : o.history()) {
            System.out.println("      " + line);
        }
        System.out.println();
    }

    private static void attempt(String label, Runnable move) {
        try {
            move.run();
            System.out.println("  OK   " + label);
        } catch (IllegalStateException e) {
            System.out.println("  X    " + label);
            System.out.println("       " + e.getMessage());
        }
    }
}
