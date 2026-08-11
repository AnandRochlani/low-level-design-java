import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        System.out.println("== 1. equals says yes, the HashSet says no ==");
        BadSeat a = new BadSeat("A", 12);
        BadSeat b = new BadSeat("A", 12);
        Set<BadSeat> booked = new HashSet<>();
        booked.add(a);
        System.out.println("  a.equals(b)        = " + a.equals(b));
        System.out.println("  booked.contains(b) = " + booked.contains(b) + "   <- the bug");
        booked.add(b);
        System.out.println("  booked after add(b)= " + booked + "  size=" + booked.size());

        Map<BadSeat, String> holder = new HashMap<>();
        holder.put(a, "Anand");
        System.out.println("  holder.get(b)      = " + holder.get(b));

        System.out.println("== 2. the same run with hashCode() present ==");
        GoodSeat c = new GoodSeat("A", 12);
        GoodSeat d = new GoodSeat("A", 12);
        Set<GoodSeat> booked2 = new HashSet<>();
        booked2.add(c);
        System.out.println("  c.equals(d)         = " + c.equals(d));
        System.out.println("  booked2.contains(d) = " + booked2.contains(d));
        booked2.add(d);
        System.out.println("  booked2 after add(d)= " + booked2 + "  size=" + booked2.size());

        System.out.println("== 3. the hash codes themselves ==");
        System.out.println("  bad  a==b values, hashCodes equal? " + (a.hashCode() == b.hashCode()));
        System.out.println("  good c==d values, hashCodes equal? " + (c.hashCode() == d.hashCode()));

        System.out.println("== 4. a record gets it free ==");
        Seat r1 = new Seat("A", 12);
        Seat r2 = new Seat("A", 12);
        Set<Seat> booked3 = new HashSet<>();
        booked3.add(r1);
        System.out.println("  r1.equals(r2)       = " + r1.equals(r2));
        System.out.println("  hashCodes equal?    = " + (r1.hashCode() == r2.hashCode()));
        System.out.println("  booked3.contains(r2)= " + booked3.contains(r2));

        System.out.println("== 5. a key that moves after it is filed ==");
        MutableKey key = new MutableKey("A", 12);
        Set<MutableKey> seats = new HashSet<>();
        seats.add(key);
        System.out.println("  contains(key) before = " + seats.contains(key));
        key.setRow("B");
        System.out.println("  contains(key) after setRow(\"B\") = " + seats.contains(key));
        System.out.println("  but the set still prints it: " + seats);

        System.out.println("== 6. Comparable = one natural order ==");
        List<Seat> row = new ArrayList<>(List.of(
                new Seat("B", 3), new Seat("A", 12), new Seat("A", 2), new Seat("C", 1)));
        System.out.println("  unsorted : " + row);
        java.util.Collections.sort(row);
        System.out.println("  sorted   : " + row);

        System.out.println("== 7. Comparator = as many orders as the screen needs ==");
        List<Booking> bookings = new ArrayList<>(List.of(
                new Booking("BK-3", "Meera", 90000, 2),
                new Booking("BK-1", "Anand", 45000, 4),
                new Booking("BK-2", "Zoya", 45000, 1)));

        List<Booking> byId = new ArrayList<>(bookings);
        java.util.Collections.sort(byId);
        System.out.println("  natural (id)      : " + byId);

        List<Booking> byValue = new ArrayList<>(bookings);
        byValue.sort(Comparator.comparingInt(Booking::amountPaise).reversed()
                .thenComparing(Booking::customer));
        System.out.println("  amount desc, name : " + byValue);

        List<Booking> bySeats = new ArrayList<>(bookings);
        bySeats.sort(Comparator.comparingInt(Booking::seats));
        System.out.println("  seats asc         : " + bySeats);
    }
}
