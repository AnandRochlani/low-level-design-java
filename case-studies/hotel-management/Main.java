import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Main {

    static final LocalDate AUG10 = LocalDate.of(2026, 8, 10);
    static final LocalDate AUG11 = LocalDate.of(2026, 8, 11);
    static final LocalDate AUG12 = LocalDate.of(2026, 8, 12);
    static final LocalDate AUG13 = LocalDate.of(2026, 8, 13);
    static final LocalDate AUG15 = LocalDate.of(2026, 8, 15);
    static final LocalDate AUG17 = LocalDate.of(2026, 8, 17);

    public static void main(String[] args) {
        Hotel hotel = new Hotel("Kanha Grand");
        hotel.addType(new RoomType("DLX", "Deluxe King", 600_000, 2));
        hotel.addType(new RoomType("STD", "Standard Twin", 350_000, 2));
        hotel.addType(new RoomType("STE", "Suite", 1_200_000, 4));
        hotel.addRoom(new Room("301", "DLX", 3));
        hotel.addRoom(new Room("302", "DLX", 3));
        hotel.addRoom(new Room("303", "DLX", 3));
        hotel.addRoom(new Room("201", "STD", 2));
        hotel.addRoom(new Room("202", "STD", 2));
        hotel.addRoom(new Room("401", "STE", 4));

        RatePlan rates = new RatePlan(25);                 // +25% Fri & Sat
        ReservationService svc = new ReservationService(hotel, rates);

        DateRange tueToFri = new DateRange(AUG10, AUG13);
        DateRange friToSun = new DateRange(AUG13, AUG15);

        System.out.println(hotel.name() + " | DLX rooms " + hotel.roomsOfType("DLX")
                + " | STD rooms " + hotel.roomsOfType("STD"));

        System.out.println("== 1. search a TYPE, not a room ==");
        System.out.println("  DLX " + tueToFri + "  available = " + svc.availableCount("DLX", tueToFri));
        for (LocalDate n : tueToFri.nights()) {
            System.out.println("    night " + n + " " + n.getDayOfWeek()
                    + "  rate " + rates.nightlyRateInPaise(hotel.type("DLX"), n) / 100
                    + (rates.isWeekendNight(n) ? "  <- weekend +25%" : ""));
        }
        System.out.println("  quote = Rs." + svc.quote("DLX", tueToFri) / 100 + " for 3 nights");

        System.out.println("== 2. reserve: no room number is chosen ==");
        Reservation rhea = svc.reserve("rhea", "DLX", tueToFri).orElseThrow();
        print(rhea);
        System.out.println("  DLX available now = " + svc.availableCount("DLX", tueToFri));

        System.out.println("== 3. the fragmentation trap (2 STD rooms) ==");
        Reservation kabir = svc.reserve("kabir", "STD", new DateRange(AUG10, AUG11)).orElseThrow();
        Reservation meera = svc.reserve("meera", "STD", new DateRange(AUG11, AUG12)).orElseThrow();
        System.out.println("  " + kabir.id() + " " + kabir.stay() + " | " + meera.id() + " " + meera.stay());
        DateRange twoNights = new DateRange(AUG10, AUG12);
        System.out.println("  asking for STD " + twoNights);
        System.out.println("    naive (count reservations touching the range) = " + svc.naiveAvailableCount("STD", twoNights));
        System.out.println("    peak-night                                    = " + svc.availableCount("STD", twoNights));
        System.out.println("    occupied " + AUG10 + " = " + svc.occupiedOn("STD", AUG10)
                + " , " + AUG11 + " = " + svc.occupiedOn("STD", AUG11));
        Optional<Reservation> sana = svc.reserve("sana", "STD", twoNights);
        System.out.println("  booked? " + sana.isPresent() + " -> " + sana.map(Reservation::id).orElse("REFUSED"));

        System.out.println("== 4. the changeover day is not a conflict ==");
        System.out.println("  rhea " + rhea.stay() + " overlaps " + friToSun + " ? " + rhea.stay().overlaps(friToSun));
        Reservation ishan = svc.reserve("ishan", "DLX", friToSun).orElseThrow();
        for (LocalDate n : friToSun.nights()) {
            System.out.println("    night " + n + " " + n.getDayOfWeek()
                    + "  rate " + rates.nightlyRateInPaise(hotel.type("DLX"), n) / 100
                    + (rates.isWeekendNight(n) ? "   <- weekend +25%" : ""));
        }
        System.out.println("  " + ishan.id() + " " + ishan.stay() + " " + ishan.totalLabel()
                + " vs midweek 2 nights Rs." + svc.quote("DLX", new DateRange(AUG10, AUG12)) / 100
                + "  (DLX available " + friToSun + " = " + svc.availableCount("DLX", friToSun) + ")");

        System.out.println("== 5. fill the type, then refuse cleanly ==");
        Reservation arjun = svc.reserve("arjun", "DLX", tueToFri).orElseThrow();
        Reservation neha = svc.reserve("neha", "DLX", tueToFri).orElseThrow();
        System.out.println("  " + arjun.id() + " ok | " + neha.id() + " ok | DLX available = "
                + svc.availableCount("DLX", tueToFri));
        Optional<Reservation> vikram = svc.reserve("vikram", "DLX", tueToFri);
        System.out.println("  vikram booked? " + vikram.isPresent() + " -> " + vikram.map(Reservation::id).orElse("NO AVAILABILITY"));

        System.out.println("== 6. group booking is all-or-nothing ==");
        DateRange weekend = new DateRange(AUG15, AUG17);
        System.out.println("  STD available " + weekend + " = " + svc.availableCount("STD", weekend));
        List<Reservation> tooBig = svc.reserveGroup("tour-op", "STD", weekend, 3);
        System.out.println("  block of 3 -> " + tooBig.size() + " reservations created (partial booking never happens)");
        List<Reservation> block = svc.reserveGroup("tour-op", "STD", weekend, 2);
        System.out.println("  block of 2 -> " + block.size() + " created, group " + block.get(0).groupId());
        block.forEach(Main::print);

        System.out.println("== 7. check-in: NOW a physical room is chosen ==");
        System.out.println("  before: " + rhea.id() + " room = " + rhea.assignedRoom());
        Room rheaRoom = svc.checkIn(rhea.id()).orElseThrow();
        Room arjunRoom = svc.checkIn(arjun.id()).orElseThrow();
        System.out.println("  after : " + rhea.id() + " -> " + rheaRoom.number() + " " + rhea.status()
                + " | " + arjun.id() + " -> " + arjunRoom.number());
        System.out.println("  DLX rooms " + hotel.roomsOfType("DLX"));

        System.out.println("== 8. early check-out re-prices and gives the night back ==");
        DateRange lastNight = new DateRange(AUG12, AUG13);
        System.out.println("  DLX available " + lastNight + " before = " + svc.availableCount("DLX", lastNight));
        System.out.println("  rhea booked " + rhea.stay() + " for " + rhea.totalLabel() + ", leaves " + AUG12);
        int refund = svc.checkOut(rhea.id(), AUG12);
        System.out.println("  billed Rs." + refund / 100 + " for " + rhea.stay() + " , status " + rhea.status());
        System.out.println("  DLX available " + lastNight + " after  = " + svc.availableCount("DLX", lastNight));

        System.out.println("== 9. sellable != clean (the housekeeping gap) ==");
        System.out.println("  DLX rooms " + hotel.roomsOfType("DLX"));
        System.out.println("  system says available " + lastNight + " : " + svc.availableCount("DLX", lastNight)
                + " | physically READY right now : " + hotel.readyRoomsOfType("DLX"));
        svc.housekeepingDone("301");
        System.out.println("  after housekeeping     : " + hotel.readyRoomsOfType("DLX"));

        System.out.println("== 10. cancellation returns inventory ==");
        System.out.println("  cancel " + neha.id() + " ? " + svc.cancel(neha.id())
                + " | DLX available " + tueToFri + " = " + svc.availableCount("DLX", tueToFri));
        System.out.println("  cancel " + arjun.id() + " (already checked in) ? " + svc.cancel(arjun.id()));
    }

    static void print(Reservation r) {
        System.out.println("  " + r.id() + "  " + r.guestId() + "  " + r.roomTypeCode() + "  "
                + r.stay() + "  " + r.totalLabel() + "  " + r.status() + "  room=" + r.assignedRoom());
    }
}
