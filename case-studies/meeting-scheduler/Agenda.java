import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Everything one resource is busy with. A person has one; so does a room.
 * The scheduler never asks "is this room a person?" — both answer the same two questions.
 */
public final class Agenda {

    /** One booked block, tagged with the meeting that put it there. */
    public record Entry(TimeSlot slot, String meetingId, String title) {
        @Override
        public String toString() {
            return meetingId + " \"" + title + "\"";
        }
    }

    private final String ownerLabel;
    private final List<Entry> entries = new ArrayList<>();

    public Agenda(String ownerLabel) {
        this.ownerLabel = ownerLabel;
    }

    public String owner() {
        return ownerLabel;
    }

    void add(Entry entry) {
        entries.add(entry);
    }

    void removeMeeting(String meetingId) {
        entries.removeIf(e -> e.meetingId().equals(meetingId));
    }

    /** The first already-booked block this slot collides with, if any. */
    public Optional<Entry> firstClashWith(TimeSlot candidate) {
        return entries.stream()
                .sorted(Comparator.comparing(Entry::slot))
                .filter(e -> e.slot().overlaps(candidate))
                .findFirst();
    }

    /** Busy blocks clipped to the search window, earliest first. */
    public List<TimeSlot> busyWithin(TimeSlot window) {
        return entries.stream()
                .map(Entry::slot)
                .flatMap(s -> s.clippedTo(window).stream())
                .sorted()
                .toList();
    }

    public List<Entry> entries() {
        return entries.stream().sorted(Comparator.comparing(Entry::slot)).toList();
    }
}
