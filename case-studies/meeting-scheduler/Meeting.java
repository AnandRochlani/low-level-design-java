import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One booked meeting: a slot, a room, and a set of people who have or haven't answered. */
public final class Meeting {

    public enum Rsvp { PENDING, ACCEPTED, DECLINED }

    private final String id;
    private final String title;
    private final Person organizer;
    private final Room room;
    private final TimeSlot slot;
    private final ZoneId organizerZone;
    private final Map<Person, Rsvp> responses = new LinkedHashMap<>();

    Meeting(String id, String title, Person organizer, Room room, TimeSlot slot, List<Person> invitees) {
        this.id = id;
        this.title = title;
        this.organizer = organizer;
        this.room = room;
        this.slot = slot;
        this.organizerZone = organizer.homeZone();
        this.responses.put(organizer, Rsvp.ACCEPTED);
        for (Person p : invitees) {
            this.responses.putIfAbsent(p, Rsvp.PENDING);
        }
    }

    public String id() { return id; }
    public String title() { return title; }
    public Person organizer() { return organizer; }
    public Room room() { return room; }
    public TimeSlot slot() { return slot; }

    /** The zone the organizer picked the time in. Kept because a recurring rule needs it. */
    public ZoneId organizerZone() { return organizerZone; }

    public List<Person> attendees() {
        return List.copyOf(responses.keySet());
    }

    public int headcount() {
        return responses.size();
    }

    public Rsvp responseOf(Person person) {
        return responses.getOrDefault(person, Rsvp.PENDING);
    }

    void record(Person person, Rsvp answer) {
        if (!responses.containsKey(person)) {
            throw new IllegalArgumentException(person + " was not invited to " + id);
        }
        responses.put(person, answer);
    }

    public String rsvpSummary() {
        long yes = responses.values().stream().filter(r -> r == Rsvp.ACCEPTED).count();
        long no = responses.values().stream().filter(r -> r == Rsvp.DECLINED).count();
        long waiting = responses.values().stream().filter(r -> r == Rsvp.PENDING).count();
        return yes + " accepted, " + no + " declined, " + waiting + " pending";
    }

    public String describe(ZoneId zone) {
        return id + "  \"" + title + "\"  " + room.name() + "  "
                + slot.in(zone) + "  " + attendees() + " (" + headcount() + "/" + room.capacity() + ")";
    }

    @Override
    public String toString() {
        return id + " \"" + title + "\"";
    }
}
