import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A half-open rental window: you get the car on {@code start} and give it back on {@code end}. */
public record DateRange(LocalDate start, LocalDate end) {

    public DateRange {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("return must be after pickup: " + start + " -> " + end);
        }
    }

    public long days() { return ChronoUnit.DAYS.between(start, end); }

    /** Half-open, so a car returned on the 15th can go out again on the 15th. */
    public boolean overlaps(DateRange other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public String toString() { return start + ".." + end + " (" + days() + "d)"; }
}
