# Hotel Management

> You reserve a room *type*, not a room number — which is the whole insight.

**Difficulty** ★★☆ · **9 files** · **9 types** · compiles and runs on JDK 25 · **Patterns:** Value Object

## The problem

Design hotel reservations: search availability for a date range, quote a price, hold a booking, check in and check out.

## What this implementation covers

- Availability by room type over a date range
- Per-night rate plans, including different rates on different nights
- Reservation lifecycle through check-in and check-out
- Overbooking prevented by counting inventory, not rooms

## Deliberately out of scope

- Payments, deposits and cancellation fees
- Housekeeping and maintenance states beyond a ready flag
- Multi-property chains

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class DateRange {
        <<record>>
    }
    class Hotel
    class RatePlan
    class Reservation
    class ReservationService
    class ReservationStatus {
        <<enum>>
    }
    class Room
    class RoomType {
        <<record>>
    }
    class Status {
        <<enum>>
    }
    Hotel --> Room
    Hotel --> RoomType
    Reservation --> DateRange
    Reservation --> ReservationStatus
    ReservationService --> Hotel
    ReservationService --> RatePlan
    ReservationService --> Reservation
    Room --> Status
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Reservations hold a room *type*, and a specific room is assigned at check-in**

This is how hotels actually work, and it is the difference between an implementation that can sell its last room and one that fragments inventory into unsellable gaps.

**`DateRange` is a value object with real overlap logic**

Half-open ranges mean a checkout on the 13th and a checkin on the 13th do not collide. Off-by-one here is the classic bug in this question.

**Rates are per night, not per stay**

Because weekend pricing exists. A single nightly rate cannot express it.

## Run it

```bash
cd case-studies/hotel-management
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Kanha Grand | DLX rooms [301(DLX,READY), 302(DLX,READY), 303(DLX,READY)] | STD rooms [201(STD,READY), 202(STD,READY)]
== 1. search a TYPE, not a room ==
  DLX 2026-08-10->2026-08-13 (3n)  available = 3
    night 2026-08-10 MONDAY  rate 6000
    night 2026-08-11 TUESDAY  rate 6000
    night 2026-08-12 WEDNESDAY  rate 6000
  quote = Rs.18000 for 3 nights
== 2. reserve: no room number is chosen ==
  RS-501  rhea  DLX  2026-08-10->2026-08-13 (3n)  Rs.18000  CONFIRMED  room=unassigned
  DLX available now = 2
== 3. the fragmentation trap (2 STD rooms) ==
  RS-502 2026-08-10->2026-08-11 (1n) | RS-503 2026-08-11->2026-08-12 (1n)
  asking for STD 2026-08-10->2026-08-12 (2n)
    naive (count reservations touching the range) = 0
    peak-night                                    = 1
    occupied 2026-08-10 = 1 , 2026-08-11 = 1
  booked? true -> RS-504
== 4. the changeover day is not a conflict ==
  rhea 2026-08-10->2026-08-13 (3n) overlaps 2026-08-13->2026-08-15 (2n) ? false
    night 2026-08-13 THURSDAY  rate 6000
    night 2026-08-14 FRIDAY  rate 7500   <- weekend +25%
  RS-505 2026-08-13->2026-08-15 (2n) Rs.13500 vs midweek 2 nights Rs.12000  (DLX available 2026-08-13->2026-08-15 (2n) = 2)
== 5. fill the type, then refuse cleanly ==
  RS-506 ok | RS-507 ok | DLX available = 0
  vikram booked? false -> NO AVAILABILITY
== 6. group booking is all-or-nothing ==
  STD available 2026-08-15->2026-08-17 (2n) = 2
  block of 3 -> 0 reservations created (partial booking never happens)
  block of 2 -> 2 created, group GRP-11
  RS-508  tour-op  STD  2026-08-15->2026-08-17 (2n)  Rs.7875  CONFIRMED  room=unassigned
  RS-509  tour-op  STD  2026-08-15->2026-08-17 (2n)  Rs.7875  CONFIRMED  room=unassigned
== 7. check-in: NOW a physical room is chosen ==
  before: RS-501 room = unassigned
  after : RS-501 -> 301 CHECKED_IN | RS-506 -> 302
  DLX rooms [301(DLX,OCCUPIED), 302(DLX,OCCUPIED), 303(DLX,READY)]
== 8. early check-out re-prices and gives the night back ==
  DLX available 2026-08-12->2026-08-13 (1n) before = 0
  rhea booked 2026-08-10->2026-08-13 (3n) for Rs.18000, leaves 2026-08-12
  billed Rs.12000 for 2026-08-10->2026-08-12 (2n) , status CHECKED_OUT
  DLX available 2026-08-12->2026-08-13 (1n) after  = 1
== 9. sellable != clean (the housekeeping gap) ==
  DLX rooms [301(DLX,DIRTY), 302(DLX,OCCUPIED), 303(DLX,READY)]
  system says available 2026-08-12->2026-08-13 (1n) : 1 | physically READY right now : [303(DLX,READY)]
  after housekeeping     : [301(DLX,READY), 303(DLX,READY)]
== 10. cancellation returns inventory ==
  cancel RS-507 ? true | DLX available 2026-08-10->2026-08-13 (3n) = 2
  cancel RS-506 (already checked in) ? false
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
