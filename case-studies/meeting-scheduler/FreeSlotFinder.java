import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Common free time across N calendars: sort busy blocks, sweep, merge, invert.
 * O(n log n), and the only interesting part is where the boundaries are strict.
 */
public final class FreeSlotFinder {

    private FreeSlotFinder() {}

    public static List<TimeSlot> commonFreeSlots(List<Agenda> agendas, TimeSlot window, Duration atLeast) {
        List<TimeSlot> busy = new ArrayList<>();
        for (Agenda agenda : agendas) {
            busy.addAll(agenda.busyWithin(window));
        }
        busy.sort(Comparator.naturalOrder());  // TimeSlot is Comparable: start, then end
        return invert(merge(busy), window, atLeast);
    }

    /**
     * Collapse overlapping AND touching busy blocks. Touching matters: 10:00-11:00 next to
     * 11:00-12:00 leaves a zero-length hole, and a zero-length hole is not a free slot.
     */
    static List<TimeSlot> merge(List<TimeSlot> sortedBusy) {
        List<TimeSlot> merged = new ArrayList<>();
        for (TimeSlot block : sortedBusy) {
            if (merged.isEmpty()) {
                merged.add(block);
                continue;
            }
            TimeSlot last = merged.get(merged.size() - 1);
            if (block.start().isAfter(last.end())) {
                merged.add(block);             // a real gap between them
            } else {
                Instant end = last.end().isAfter(block.end()) ? last.end() : block.end();
                merged.set(merged.size() - 1, new TimeSlot(last.start(), end));
            }
        }
        return merged;
    }

    /** The complement of the busy blocks inside the window, keeping only gaps long enough to use. */
    static List<TimeSlot> invert(List<TimeSlot> mergedBusy, TimeSlot window, Duration atLeast) {
        List<TimeSlot> free = new ArrayList<>();
        Instant cursor = window.start();
        for (TimeSlot block : mergedBusy) {
            keepIfLongEnough(free, cursor, block.start(), atLeast);
            if (block.end().isAfter(cursor)) {
                cursor = block.end();
            }
        }
        keepIfLongEnough(free, cursor, window.end(), atLeast);
        return free;
    }

    private static void keepIfLongEnough(List<TimeSlot> out, Instant from, Instant to, Duration atLeast) {
        if (from.isBefore(to) && Duration.between(from, to).compareTo(atLeast) >= 0) {
            out.add(new TimeSlot(from, to));
        }
    }
}
