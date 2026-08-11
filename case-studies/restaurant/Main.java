import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        Restaurant chowk = new Restaurant("Chowk & Co · Koramangala");

        chowk.addTable(new DiningTable("T1", 2));
        chowk.addTable(new DiningTable("T4", 4));
        chowk.addTable(new DiningTable("T7", 6));

        chowk.addMenuItem(new MenuItem("S1", "Paneer Tikka",   32000, Course.STARTERS));
        chowk.addMenuItem(new MenuItem("S2", "Rasam Shot",      8950, Course.STARTERS));
        chowk.addMenuItem(new MenuItem("M1", "Dal Bukhara",    38000, Course.MAINS));
        chowk.addMenuItem(new MenuItem("M2", "Lamb Rogan Josh",56000, Course.MAINS));
        chowk.addMenuItem(new MenuItem("M3", "Butter Naan",     8000, Course.MAINS));
        chowk.addMenuItem(new MenuItem("D1", "Gulab Jamun",    14000, Course.DESSERTS));

        chowk.subscribe(new KitchenDisplay("HOT-PASS"));
        chowk.subscribe(new ServerHandheld("Meera"));

        System.out.println(chowk.branch());

        System.out.println("== 1. reservation, then a walk-in that has to be refused ==");
        chowk.reserve("T4", "Kapoor");
        System.out.println("  free tables for a party of 4: " + chowk.freeTables(4));
        try {
            chowk.seat("T4", 4, "walk-in");
        } catch (IllegalStateException e) {
            System.out.println("  ! refused: " + e.getMessage());
        }

        System.out.println("== 2. the reserved party arrives and is seated ==");
        chowk.seat("T4", 4, "Kapoor");
        chowk.printFloor();

        System.out.println("== 3. open an order (a table nobody sits at cannot have one) ==");
        try {
            chowk.openOrder("T7", 2);
        } catch (IllegalStateException e) {
            System.out.println("  ! refused: " + e.getMessage());
        }
        Order order = chowk.openOrder("T4", 4);
        System.out.println("  " + order);

        System.out.println("== 4. starters, per seat ==");
        order.addLine(chowk.item("S1"), 2, 1);
        order.addLine(chowk.item("S2"), 1, 2);
        order.addLine(chowk.item("S2"), 1, 3);
        order.fire(Course.STARTERS);
        order.serve(Course.STARTERS);
        System.out.println("  state -> " + order.state());

        System.out.println("== 5. mains, added AFTER the order was created ==");
        order.addLine(chowk.item("M1"), 1, 1);
        order.addLine(chowk.item("M2"), 1, 4);
        order.addLine(chowk.item("M3"), 4, 1);
        order.fire(Course.MAINS);
        order.serve(Course.MAINS);

        System.out.println("== 6. bill as of right now (a projection, not a stored number) ==");
        Bill beforeComp = Bill.of(order);
        System.out.println("  total = " + Bill.rupees(beforeComp.totalPaise()));

        System.out.println("== 7. the rogan josh comes back cold: comp it ==");
        order.comp(5, "sent back cold");
        Bill afterComp = Bill.of(order);
        System.out.println("  same Order object, recomputed bill = " + Bill.rupees(afterComp.totalPaise())
                + "   (was " + Bill.rupees(beforeComp.totalPaise()) + ")");

        System.out.println("== 8. a late dessert, mid-meal, on a SERVING order ==");
        order.addLine(chowk.item("D1"), 2, 3);
        order.fire(Course.DESSERTS);
        order.serve(Course.DESSERTS);

        System.out.println("== 9. the itemized bill ==");
        Bill bill = Bill.of(order);
        bill.print();

        System.out.println("== 10. equal split, two payers ==");
        printSplit(order, bill, new EqualSplit(List.of("Kapoor", "Rhea")));

        System.out.println("== 11. itemized split, same bill, same order ==");
        Map<Integer, String> seats = new LinkedHashMap<>();
        seats.put(1, "Kapoor");
        seats.put(2, "Kapoor");
        seats.put(3, "Rhea");
        seats.put(4, "Rhea");
        printSplit(order, bill, new BySeatSplit(seats));

        System.out.println("== 12. settle and clear the table ==");
        chowk.closeOut("T4");
        System.out.println("  order state -> " + order.state());
        chowk.printFloor();

        System.out.println("== 13. failure: add an item to a settled order ==");
        try {
            order.addLine(chowk.item("D1"), 1, 2);
        } catch (IllegalStateException e) {
            System.out.println("  ! " + e.getMessage());
        }

        System.out.println("== 14. failure: comp something after the money is taken ==");
        try {
            order.comp(1, "manager goodwill");
        } catch (IllegalStateException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    private static void printSplit(Order order, Bill bill, SplitPolicy policy) {
        List<SplitPolicy.Share> shares = policy.split(order, bill);
        System.out.println("  policy = " + policy.name());
        for (SplitPolicy.Share s : shares) {
            System.out.printf("   %-8s%10s   [%s]%n", s.payer(), Bill.rupees(s.amountPaise()), s.basis());
        }
        int sum = SplitPolicy.sum(shares);
        System.out.println("   shares add up to " + Bill.rupees(sum)
                + "  == bill total? " + (sum == bill.totalPaise()));
    }
}
