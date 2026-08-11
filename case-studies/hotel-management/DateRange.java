import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * A stay: check-in date inclusive, check-out date EXCLUSIVE.
 * You sleep in the room on the check-in date. You do not sleep in it on the
 * check-out date - so 10th-to-12th and 12th-to-14th do not conflict.
 * Getting that boundary wrong costs a hotel one sellable night per room per changeover.
 */
public record DateRange(LocalDate checkIn, LocalDate checkOut) {

    public DateRange {
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("check-out must be after check-in: " + checkIn + " -> " + checkOut);
        }
    }

    public int nightCount() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** The nights actually slept in - check-out date excluded. */
    public List<LocalDate> nights() {
        return checkIn.datesUntil(checkOut).toList();
    }

    public boolean covers(LocalDate night) {
        return !night.isBefore(checkIn) && night.isBefore(checkOut);
    }

    /** Half-open overlap. Note the strict isBefore on BOTH sides - that is the changeover rule. */
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public DateRange endingOn(LocalDate newCheckOut) {
        return new DateRange(checkIn, newCheckOut);
    }

    @Override
    public String toString() {
        return checkIn + "->" + checkOut + " (" + nightCount() + "n)";
    }
}
