import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class Main {

    static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    static final ZoneId NYC = ZoneId.of("America/New_York");
    static final LocalDate DAY = LocalDate.of(2026, 9, 15);
    static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("dd MMM HH:mm z", Locale.ENGLISH);

    public static void main(String[] args) {
        Room everest = new Room("R1", "Everest", 10);
        Room denali = new Room("R2", "Denali", 6);
        Room fuji = new Room("R3", "Fuji", 2);

        Person asha = new Person("U1", "Asha", IST);
        Person ravi = new Person("U2", "Ravi", IST);
        Person meera = new Person("U3", "Meera", IST);
        Person kiran = new Person("U4", "Kiran", IST);

        Scheduler scheduler = new Scheduler();

        System.out.println("Nimbus Labs | rooms: Everest(10), Denali(6), Fuji(2) | "
                + DAY.getDayOfWeek() + " " + DAY + " | shown in " + IST);

        System.out.println("== 1. book a room ==");
        BookingResult first = scheduler.book("Sprint kickoff", asha, List.of(ravi, meera),
                everest, on("10:00", "11:00"));
        show(first);

        System.out.println("== 2. same room, an overlapping slot ==");
        show(scheduler.book("Vendor call", asha, List.of(), everest, on("10:30", "11:30")));

        System.out.println("== 3. back-to-back: 11:00 starts the instant 10:00-11:00 ends ==");
        TimeSlot ten = on("10:00", "11:00");
        TimeSlot eleven = on("11:00", "12:00");
        System.out.println("  [10:00,11:00).overlaps([11:00,12:00)) = " + ten.overlaps(eleven));
        show(scheduler.book("Design review", asha, List.of(meera), everest, eleven));

        System.out.println("== 4. room free, attendee is not ==");
        show(scheduler.book("Quick sync", kiran, List.of(ravi), denali, on("10:15", "10:45")));

        System.out.println("== 5. room too small ==");
        show(scheduler.book("All-hands prep", kiran, List.of(asha, ravi, meera), fuji, on("14:00", "15:00")));

        System.out.println("== 6. filling three calendars ==");
        show(scheduler.book("Budget", asha, List.of(), denali, on("13:00", "14:00")));
        show(scheduler.book("Migration", ravi, List.of(), denali, on("15:00", "16:30")));
        show(scheduler.book("Interview", meera, List.of(), everest, on("16:00", "17:00")));

        System.out.println("== 7. free-slot search across Asha, Ravi, Meera ==");
        TimeSlot workday = on("09:00", "18:00");
        for (Person p : List.of(asha, ravi, meera)) {
            System.out.println("  busy " + pad(p.name()) + " " + clockList(scheduler.agendaOf(p).busyWithin(workday)));
        }
        List<TimeSlot> hour = scheduler.findFreeSlots(List.of(asha, ravi, meera), workday, Duration.ofMinutes(60));
        System.out.println("  free >= 60m: " + clockList(hour));
        List<TimeSlot> longer = scheduler.findFreeSlots(List.of(asha, ravi, meera), workday, Duration.ofMinutes(90));
        System.out.println("  free >= 90m: " + (longer.isEmpty() ? "none today" : clockList(longer)));

        System.out.println("== 8. book the first gap the search returned ==");
        show(scheduler.book("Retro", asha, List.of(ravi, meera), everest, hour.get(0)));

        System.out.println("== 9. a recurring meeting is a rule, not a list ==");
        Recurrence.Weekly standup = new Recurrence.Weekly(DayOfWeek.MONDAY, LocalTime.of(9, 30),
                Duration.ofMinutes(30), IST);
        System.out.println("  rule: " + standup.describe());
        TimeSlot nextYear = new TimeSlot(DAY.atStartOfDay(IST).toInstant(),
                DAY.plusYears(1).atStartOfDay(IST).toInstant());
        System.out.println("  occurrence objects built so far: " + Recurrence.MATERIALISED.get());
        standup.occurrencesWithin(nextYear).limit(2)
                .forEach(s -> System.out.println("    next: " + s.in(IST)));
        System.out.println("  built after asking for 2: " + Recurrence.MATERIALISED.get());
        long everyOne = standup.occurrencesWithin(nextYear).count();
        System.out.println("  the same rule expanded eagerly over a year: " + everyOne
                + " occurrences, built total " + Recurrence.MATERIALISED.get());

        System.out.println("== 10. delete just THIS occurrence ==");
        Recurrence.Weekly patched = standup.skipping(LocalDate.of(2026, 9, 28));
        patched.occurrencesWithin(nextYear).limit(3)
                .forEach(s -> System.out.println("    next: " + s.in(IST)));
        System.out.println("  rule now: " + patched.describe());

        System.out.println("== 11. the same 09:00 rule across a DST change ==");
        Recurrence.Weekly newYork = new Recurrence.Weekly(DayOfWeek.MONDAY, LocalTime.of(9, 0),
                Duration.ofMinutes(60), NYC);
        TimeSlot dstWindow = new TimeSlot(
                LocalDate.of(2026, 10, 20).atStartOfDay(NYC).toInstant(),
                LocalDate.of(2026, 11, 10).atStartOfDay(NYC).toInstant());
        newYork.occurrencesWithin(dstWindow).forEach(s -> System.out.println(
                "    " + STAMP.format(s.start().atZone(NYC))
                        + "   = " + s.start() + "   (IST " + s.clockIn(IST) + ")"));

        System.out.println("== 12. Meera declines ==");
        Meeting kickoff = ((BookingResult.Booked) first).meeting();
        scheduler.respond(kickoff, meera, Meeting.Rsvp.DECLINED);
        System.out.println("  " + kickoff + " -> " + kickoff.rsvpSummary()
                + "; invitees " + kickoff.attendees() + ", meeting still on");
        System.out.println("  Meera free 10:00-11:00 now? "
                + scheduler.agendaOf(meera).firstClashWith(ten).isEmpty());
    }

    static void show(BookingResult result) {
        switch (result) {
            case BookingResult.Booked(Meeting m) -> System.out.println("  BOOKED    " + m.describe(IST));
            case BookingResult.Rejected(String why) -> System.out.println("  REJECTED  " + why);
        }
    }

    static TimeSlot on(String from, String to) {
        Instant start = DAY.atTime(LocalTime.parse(from)).atZone(IST).toInstant();
        Instant end = DAY.atTime(LocalTime.parse(to)).atZone(IST).toInstant();
        return new TimeSlot(start, end);
    }

    static String clockList(List<TimeSlot> slots) {
        return slots.stream().map(s -> s.clockIn(IST)).toList().toString();
    }

    static String pad(String name) {
        return String.format("%-6s", name);
    }
}
