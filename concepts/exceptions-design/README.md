# Exception Design

> A swallowed exception charges a customer and parks their car nowhere.

**Difficulty** ★★☆ · **12 files** · **11 types** · compiles and runs on JDK 25

## The problem

Checked vs unchecked, exception hierarchies, and what actually happens when you catch and continue — shown on a parking domain small enough to audit line by line.

## What this implementation covers

- A domain exception hierarchy
- A `SloppyGate` that swallows failures and a `StrictGate` that does not
- The resulting inconsistent state, printed
- Where to translate exceptions at a boundary

## Class diagram

```mermaid
classDiagram
    direction LR
    class LegacyLot
    class LotFullException
    class OversizeVehicleException
    class ParkingException
    class ParkingLot
    class Registration {
        <<record>>
    }
    class SloppyGate
    class StrictGate
    class Ticket {
        <<record>>
    }
    class UnknownTicketException
    class Vehicle {
        <<record>>
    }
    ParkingException <|-- LotFullException
    ParkingException <|-- OversizeVehicleException
    LegacyLot --> Ticket
    ParkingLot --> Ticket
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**The swallowed-exception run comes first**

It ends with a car charged, parked nowhere, and occupancy that does not match reality. The fix is only convincing after you have seen that.

**Exceptions carry domain data**

`LotFullException` knows which size was requested, so the caller can act on it.

## Run it

```bash
cd concepts/exceptions-design
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. the swallowed exception ==
  BOOM barrier up | KA-01-HH-1111 (SMALL) | charged Rs.50
  BOOM barrier up | KA-01-HH-2222 (SMALL) | charged Rs.50
  BOOM barrier up | KA-01-HH-3333 (LARGE) | charged Rs.50
  lot occupancy = 2/2  <- car 3 was charged and is parked NOWHERE
== 2. the same three cars, exception respected ==
  BOOM barrier up | T-1 -> slot 1 for KA-01-HH-1111 (SMALL) | charged Rs.50
  BOOM barrier up | T-2 -> slot 2 for KA-01-HH-2222 (SMALL) | charged Rs.50
  barrier stays DOWN | no free LARGE slot (capacity 2) | recovery: redirect to overflow lot (LARGE full at capacity 2) | charged Rs.0
  lot occupancy = 2/2
== 3. one catch block, two failures, no `default` ==
  barrier stays DOWN | LARGE vehicles are not accepted here (this lot takes [SMALL]) | recovery: redirect to a LARGE lot | charged Rs.0
  lot occupancy = 0/4
== 4. validate at construction ==
  built  : KA-01-HH-4444
  refused: "ka-1-hh-4" -> IllegalArgumentException: bad registration format: ka-1-hh-4
  refused: "" -> IllegalArgumentException: registration is required
  refused: size HUGE -> size must be SMALL or LARGE, got: HUGE
== 5. Optional for a normal miss ==
  findTicket("T-1") = Optional[T-1 -> slot 1 for KA-01-HH-1111 (SMALL)]
    handled: T-1 -> slot 1 for KA-01-HH-1111 (SMALL)
  findTicket("T-9") = Optional.empty
    handled: no ticket, ask the customer to try the other gate
== 6. unchecked for a broken caller ==
  requireTicket("T-9") threw UnknownTicketException: no such ticket: T-9
== 7. the error code nobody reads ==
  three park() calls, three return codes, zero compiler warnings
  lot occupancy = 2/2  <- car 3 silently vanished
  the code car 3 actually returned = -2
== 8. the null nobody expected ==
  NullPointerException: Cannot invoke "Ticket.slot()" because the return value of "LegacyLot.findTicket(String)" is null
== 9. the message is the difference ==
  generic: RuntimeException: error
  domain : LotFullException: no free LARGE slot (capacity 2)
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
