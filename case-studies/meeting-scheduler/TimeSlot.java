import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * A half-open interval on the timeline: <b>[start, end)</b>.
 * The start instant belongs to the slot; the end instant does not.
 * Everything else in this system depends on that one sentence.
 */
public record TimeSlot(Instant start, Instant end) implements Comparable<TimeSlot> {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    public TimeSlot {
        if (start == null || end == null) {
            throw new IllegalArgumentException("a slot needs both ends");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("empty or reversed slot: " + start + " .. " + end);
        }
    }

    /**
     * Half-open overlap test. Strict {@code <} on both sides, so two slots that merely
     * touch — 10:00-11:00 and 11:00-12:00 — do NOT overlap.
     */
    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    /** True when {@code other} sits entirely inside this slot. */
    public boolean contains(TimeSlot other) {
        return !other.start.isBefore(start) && !other.end.isAfter(end);
    }

    public Duration length() {
        return Duration.between(start, end);
    }

    /** The part of this slot that falls inside {@code window}, if any. */
    public Optional<TimeSlot> clippedTo(TimeSlot window) {
        Instant s = start.isAfter(window.start) ? start : window.start;
        Instant e = end.isBefore(window.end) ? end : window.end;
        return s.isBefore(e) ? Optional.of(new TimeSlot(s, e)) : Optional.empty();
    }

    @Override
    public int compareTo(TimeSlot other) {
        int byStart = start.compareTo(other.start);
        return byStart != 0 ? byStart : end.compareTo(other.end);
    }

    /** "15 Sep 10:00-11:00" as read by a human standing in {@code zone}. */
    public String in(ZoneId zone) {
        ZonedDateTime s = start.atZone(zone);
        ZonedDateTime e = end.atZone(zone);
        return DAY.format(s) + " " + CLOCK.format(s) + "-" + CLOCK.format(e);
    }

    public String clockIn(ZoneId zone) {
        return CLOCK.format(start.atZone(zone)) + "-" + CLOCK.format(end.atZone(zone));
    }
}
