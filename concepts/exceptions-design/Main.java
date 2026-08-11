import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        Vehicle car1 = new Vehicle(new Registration("KA-01-HH-1111"), "SMALL");
        Vehicle car2 = new Vehicle(new Registration("KA-01-HH-2222"), "SMALL");
        Vehicle car3 = new Vehicle(new Registration("KA-01-HH-3333"), "LARGE");

        System.out.println("== 1. the swallowed exception ==");
        ParkingLot sloppy = new ParkingLot(2);
        SloppyGate.admit(sloppy, car1);
        SloppyGate.admit(sloppy, car2);
        SloppyGate.admit(sloppy, car3);
        System.out.println("  lot occupancy = " + sloppy.occupied() + "/" + sloppy.capacity()
                + "  <- car 3 was charged and is parked NOWHERE");

        System.out.println("== 2. the same three cars, exception respected ==");
        ParkingLot strict = new ParkingLot(2);
        StrictGate.admit(strict, car1);
        StrictGate.admit(strict, car2);
        StrictGate.admit(strict, car3);
        System.out.println("  lot occupancy = " + strict.occupied() + "/" + strict.capacity());

        System.out.println("== 3. one catch block, two failures, no `default` ==");
        ParkingLot compactOnly = new ParkingLot(4, Set.of("SMALL"));
        StrictGate.admit(compactOnly, car3);
        System.out.println("  lot occupancy = " + compactOnly.occupied() + "/" + compactOnly.capacity());

        System.out.println("== 4. validate at construction ==");
        for (String candidate : List.of("KA-01-HH-4444", "ka-1-hh-4", "")) {
            try {
                Registration reg = new Registration(candidate);
                System.out.println("  built  : " + reg);
            } catch (IllegalArgumentException e) {
                System.out.println("  refused: \"" + candidate + "\" -> "
                        + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        try {
            new Vehicle(new Registration("KA-01-HH-5555"), "HUGE");
        } catch (IllegalArgumentException e) {
            System.out.println("  refused: size HUGE -> " + e.getMessage());
        }

        System.out.println("== 5. Optional for a normal miss ==");
        for (String id : List.of("T-1", "T-9")) {
            Optional<Ticket> found = strict.findTicket(id);
            System.out.println("  findTicket(\"" + id + "\") = " + found);
            System.out.println("    handled: " + found.map(Ticket::toString)
                    .orElse("no ticket, ask the customer to try the other gate"));
        }

        System.out.println("== 6. unchecked for a broken caller ==");
        try {
            strict.requireTicket("T-9");
        } catch (UnknownTicketException e) {
            System.out.println("  requireTicket(\"T-9\") threw "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        System.out.println("== 7. the error code nobody reads ==");
        LegacyLot legacy = new LegacyLot(2);
        legacy.park(car1);
        legacy.park(car2);
        legacy.park(car3);
        System.out.println("  three park() calls, three return codes, zero compiler warnings");
        System.out.println("  lot occupancy = " + legacy.occupied() + "/2  <- car 3 silently vanished");
        System.out.println("  the code car 3 actually returned = " + LegacyLot.ERR_OVERSIZE);

        System.out.println("== 8. the null nobody expected ==");
        try {
            System.out.println("  slot = " + legacy.findTicket("L-9").slot());
        } catch (NullPointerException e) {
            System.out.println("  NullPointerException: " + e.getMessage());
        }

        System.out.println("== 9. the message is the difference ==");
        try {
            throw new RuntimeException("error");
        } catch (RuntimeException e) {
            System.out.println("  generic: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            throw new LotFullException("LARGE", 2);
        } catch (LotFullException e) {
            System.out.println("  domain : " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
