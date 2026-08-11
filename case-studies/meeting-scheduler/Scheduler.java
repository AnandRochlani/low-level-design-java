import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The service the interviewer asks you to write. It owns no time logic of its own:
 * conflicts come from {@link TimeSlot#overlaps}, gaps come from {@link FreeSlotFinder}.
 */
public final class Scheduler {

    private final Map<String, Agenda> agendas = new LinkedHashMap<>();
    private final Map<String, Meeting> meetings = new LinkedHashMap<>();
    private int nextId = 1;

    public Agenda agendaOf(Person person) {
        return agendas.computeIfAbsent(person.id(), k -> new Agenda(person.name()));
    }

    public Agenda agendaOf(Room room) {
        return agendas.computeIfAbsent(room.id(), k -> new Agenda(room.name()));
    }

    public BookingResult book(String title, Person organizer, List<Person> invitees, Room room, TimeSlot slot) {
        List<Person> attendees = new ArrayList<>(new LinkedHashSet<>(prepend(organizer, invitees)));

        if (attendees.size() > room.capacity()) {
            return new BookingResult.Rejected(
                    room.name() + " seats " + room.capacity()
                            + ", this meeting has " + attendees.size() + " attendees");
        }

        Optional<Agenda.Entry> roomClash = agendaOf(room).firstClashWith(slot);
        if (roomClash.isPresent()) {
            return new BookingResult.Rejected(
                    room.name() + " is busy: " + roomClash.get() + " "
                            + roomClash.get().slot().clockIn(organizer.homeZone())
                            + " overlaps " + slot.clockIn(organizer.homeZone()));
        }

        for (Person attendee : attendees) {
            Optional<Agenda.Entry> clash = agendaOf(attendee).firstClashWith(slot);
            if (clash.isPresent()) {
                return new BookingResult.Rejected(
                        attendee.name() + " is busy: " + clash.get() + " "
                                + clash.get().slot().clockIn(organizer.homeZone())
                                + " overlaps " + slot.clockIn(organizer.homeZone()));
            }
        }

        Meeting meeting = new Meeting(nextId(), title, organizer, room, slot, invitees);
        Agenda.Entry entry = new Agenda.Entry(slot, meeting.id(), title);
        agendaOf(room).add(entry);
        for (Person attendee : attendees) {
            agendaOf(attendee).add(entry);
        }
        meetings.put(meeting.id(), meeting);
        return new BookingResult.Booked(meeting);
    }

    /** A decline frees that person's calendar; the meeting itself survives for everyone else. */
    public void respond(Meeting meeting, Person person, Meeting.Rsvp answer) {
        meeting.record(person, answer);
        if (answer == Meeting.Rsvp.DECLINED) {
            agendaOf(person).removeMeeting(meeting.id());
        }
    }

    public List<TimeSlot> findFreeSlots(List<Person> people, TimeSlot window, Duration atLeast) {
        List<Agenda> calendars = people.stream().map(this::agendaOf).toList();
        return FreeSlotFinder.commonFreeSlots(calendars, window, atLeast);
    }

    public Optional<Meeting> meeting(String id) {
        return Optional.ofNullable(meetings.get(id));
    }

    private static List<Person> prepend(Person first, List<Person> rest) {
        List<Person> all = new ArrayList<>();
        all.add(first);
        all.addAll(rest);
        return all;
    }

    private String nextId() {
        return String.format("M-%03d", nextId++);
    }
}
