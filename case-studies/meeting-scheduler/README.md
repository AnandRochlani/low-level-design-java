# Meeting Scheduler

> Half-open intervals, so back-to-back meetings do not falsely collide.

**Difficulty** ★★☆ · **10 files** · **15 types** · compiles and runs on JDK 25 · **Patterns:** Value Object

## The problem

Design meeting room booking: find a room that fits the attendees, book a slot, reject overlaps, and suggest free slots.

## What this implementation covers

- Room booking with capacity checks
- Overlap rejection using half-open intervals
- Free-slot search across rooms
- Attendee lists and per-room agendas

## Deliberately out of scope

- Calendar invitations and notifications
- Recurring-meeting expansion beyond the basic model
- Time zone conversion for attendees

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Agenda
    class Booked {
        <<record>>
    }
    class BookingResult {
        <<interface>>
    }
    class Entry {
        <<record>>
    }
    class FreeSlotFinder
    class Meeting
    class OneOff {
        <<record>>
    }
    class Person {
        <<record>>
    }
    class Recurrence {
        <<interface>>
    }
    class Rejected {
        <<record>>
    }
    class Room {
        <<record>>
    }
    class Rsvp {
        <<enum>>
    }
    class Scheduler
    class TimeSlot {
        <<record>>
    }
    class Weekly {
        <<record>>
    }
    BookingResult <|.. Booked
    Recurrence <|.. OneOff
    BookingResult <|.. Rejected
    Recurrence <|.. Weekly
    Meeting --> Person
    Meeting --> Room
    Meeting --> Rsvp
    Meeting --> TimeSlot
    Scheduler --> Agenda
    Scheduler --> Meeting
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`TimeSlot` overlap is half-open: `[start, end)`**

The demo prints `[10:00,11:00).overlaps([11:00,12:00)) = false`. Getting this wrong makes every back-to-back booking fail, and it is the single most common bug in this question.

**Booking returns a `BookingResult`, not a boolean**

A rejection carries *which* meeting it collided with. A boolean cannot explain itself.

**Capacity is checked at booking time**

A six-person meeting cannot take the two-person room, and the refusal says why.

## Run it

```bash
cd case-studies/meeting-scheduler
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Nimbus Labs | rooms: Everest(10), Denali(6), Fuji(2) | TUESDAY 2026-09-15 | shown in Asia/Kolkata
== 1. book a room ==
  BOOKED    M-001  "Sprint kickoff"  Everest  15 Sep 10:00-11:00  [Asha, Ravi, Meera] (3/10)
== 2. same room, an overlapping slot ==
  REJECTED  Everest is busy: M-001 "Sprint kickoff" 10:00-11:00 overlaps 10:30-11:30
== 3. back-to-back: 11:00 starts the instant 10:00-11:00 ends ==
  [10:00,11:00).overlaps([11:00,12:00)) = false
  BOOKED    M-002  "Design review"  Everest  15 Sep 11:00-12:00  [Asha, Meera] (2/10)
== 4. room free, attendee is not ==
  REJECTED  Ravi is busy: M-001 "Sprint kickoff" 10:00-11:00 overlaps 10:15-10:45
== 5. room too small ==
  REJECTED  Fuji seats 2, this meeting has 4 attendees
== 6. filling three calendars ==
  BOOKED    M-003  "Budget"  Denali  15 Sep 13:00-14:00  [Asha] (1/6)
  BOOKED    M-004  "Migration"  Denali  15 Sep 15:00-16:30  [Ravi] (1/6)
  BOOKED    M-005  "Interview"  Everest  15 Sep 16:00-17:00  [Meera] (1/10)
== 7. free-slot search across Asha, Ravi, Meera ==
  busy Asha   [10:00-11:00, 11:00-12:00, 13:00-14:00]
  busy Ravi   [10:00-11:00, 15:00-16:30]
  busy Meera  [10:00-11:00, 11:00-12:00, 16:00-17:00]
  free >= 60m: [09:00-10:00, 12:00-13:00, 14:00-15:00, 17:00-18:00]
  free >= 90m: none today
== 8. book the first gap the search returned ==
  BOOKED    M-006  "Retro"  Everest  15 Sep 09:00-10:00  [Asha, Ravi, Meera] (3/10)
== 9. a recurring meeting is a rule, not a list ==
  rule: every MONDAY 09:30 Asia/Kolkata for 30m
  occurrence objects built so far: 0
    next: 21 Sep 09:30-10:00
    next: 28 Sep 09:30-10:00
  built after asking for 2: 2
  the same rule expanded eagerly over a year: 52 occurrences, built total 54
== 10. delete just THIS occurrence ==
    next: 21 Sep 09:30-10:00
    next: 05 Oct 09:30-10:00
    next: 12 Oct 09:30-10:00
  rule now: every MONDAY 09:30 Asia/Kolkata for 30m, except [2026-09-28]
== 11. the same 09:00 rule across a DST change ==
    26 Oct 09:00 EDT   = 2026-10-26T13:00:00Z   (IST 18:30-19:30)
    02 Nov 09:00 EST   = 2026-11-02T14:00:00Z   (IST 19:30-20:30)
    09 Nov 09:00 EST   = 2026-11-09T14:00:00Z   (IST 19:30-20:30)
== 12. Meera declines ==
  M-001 "Sprint kickoff" -> 1 accepted, 1 declined, 1 pending; invitees [Asha, Ravi, Meera], meeting still on
  Meera free 10:00-11:00 now? true
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
