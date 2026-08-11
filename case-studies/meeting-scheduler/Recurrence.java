import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * A recurring meeting is a <b>rule plus exceptions</b>, never a materialised list of events.
 * Occurrences are generated lazily for the window you are actually looking at.
 */
public sealed interface Recurrence {

    /** Demo instrumentation only: counts how many occurrence objects were actually built. */
    AtomicLong MATERIALISED = new AtomicLong();

    Stream<TimeSlot> occurrencesWithin(TimeSlot window);

    String describe();

    record OneOff(TimeSlot slot) implements Recurrence {
        @Override
        public Stream<TimeSlot> occurrencesWithin(TimeSlot window) {
            return slot.overlaps(window) ? Stream.of(slot) : Stream.empty();
        }

        @Override
        public String describe() {
            return "one-off " + slot.in(ZoneId.of("UTC")) + " UTC";
        }
    }

    /**
     * Every {@code day} at {@code localStart} in {@code zone}, for {@code length}, forever —
     * minus the dates in {@code skipped}. No end date, and no stored events.
     */
    record Weekly(DayOfWeek day, LocalTime localStart, Duration length, ZoneId zone, Set<LocalDate> skipped)
            implements Recurrence {

        public Weekly(DayOfWeek day, LocalTime localStart, Duration length, ZoneId zone) {
            this(day, localStart, length, zone, Set.of());
        }

        public Weekly {
            skipped = Set.copyOf(skipped);
        }

        /** "Delete just this occurrence" — a new rule with one more exception date. */
        public Weekly skipping(LocalDate date) {
            Set<LocalDate> more = new LinkedHashSet<>(skipped);
            more.add(date);
            return new Weekly(day, localStart, length, zone, more);
        }

        @Override
        public Stream<TimeSlot> occurrencesWithin(TimeSlot window) {
            LocalDate first = window.start().atZone(zone).toLocalDate();
            LocalDate last = window.end().atZone(zone).toLocalDate();
            LocalDate start = first.plusDays((7 + day.getValue() - first.getDayOfWeek().getValue()) % 7);
            return Stream.iterate(start, d -> !d.isAfter(last), d -> d.plusWeeks(1))
                    .filter(d -> !skipped.contains(d))
                    .map(this::occurrenceOn)
                    .filter(window::overlaps);
        }

        private TimeSlot occurrenceOn(LocalDate date) {
            MATERIALISED.incrementAndGet();
            // Wall-clock rule -> instant, resolved against the zone's rules on THAT date.
            var startInstant = date.atTime(localStart).atZone(zone).toInstant();
            return new TimeSlot(startInstant, startInstant.plus(length));
        }

        @Override
        public String describe() {
            return "every " + day + " " + localStart + " " + zone.getId()
                    + " for " + length.toMinutes() + "m"
                    + (skipped.isEmpty() ? "" : ", except " + skipped);
        }
    }
}
