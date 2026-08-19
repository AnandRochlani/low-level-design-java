# Ride Sharing (Uber / Ola)

> Matching and pricing as two independent strategies over one trip lifecycle.

**Difficulty** ★★★ · **15 files** · **16 types** · compiles and runs on JDK 25 · **Patterns:** Strategy, State

## The problem

Design ride hailing: riders request, drivers are matched, a fare is computed, and the trip moves through a lifecycle. Matching and pricing change independently and constantly, so they cannot be baked into the service.

## What this implementation covers

- Driver matching with a distance bound (nearest-first and top-rated)
- Standard and surge fare strategies
- The full trip state machine, with illegal transitions rejected
- Driver availability changing as trips start and end

## Deliberately out of scope

- Real geospatial indexing — distance is straight-line
- Routing, ETAs and live tracking
- Payments and driver payouts

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Driver
    class DriverMatcher {
        <<interface>>
    }
    class FareStrategy {
        <<interface>>
    }
    class Location {
        <<record>>
    }
    class Money
    class NearestDriverMatcher
    class RateCard {
        <<record>>
    }
    class RideService
    class Rider {
        <<record>>
    }
    class StandardFare
    class Status {
        <<enum>>
    }
    class SurgeFare
    class TopRatedMatcher
    class Trip
    class TripState {
        <<enum>>
    }
    class VehicleType {
        <<enum>>
    }
    DriverMatcher <|.. NearestDriverMatcher
    FareStrategy <|.. StandardFare
    FareStrategy <|.. SurgeFare
    DriverMatcher <|.. TopRatedMatcher
    Driver --> Location
    Driver --> Status
    Driver --> VehicleType
    RideService --> Driver
    RideService --> DriverMatcher
    RideService --> FareStrategy
    RideService --> Trip
    StandardFare --> RateCard
    StandardFare --> VehicleType
    Trip --> Driver
    Trip --> Location
    Trip --> Rider
    Trip --> TripState
    Trip --> VehicleType
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`DriverMatcher` and `FareStrategy` are separate interfaces**

Surge pricing and 'match the highest-rated driver' are different business decisions made by different teams. One interface for both would couple them forever.

**`TripState` transitions are validated, not assumed**

You cannot complete a trip that was never started. The demo attempts an illegal transition and prints the refusal.

**Distance is explicitly straight-line**

Naming the simplification is better than hiding it. It is also the natural bridge to the 'how would you scale matching?' follow-up.

## Run it

```bash
cd case-studies/ride-sharing
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
=== RideShare | matching=nearest-first within 6 km | pricing=standard ===
  Farhan  MINI   4.30*  AVAILABLE  707 m from Indiranagar
  Ganesh  MINI   4.90*  AVAILABLE  2608 m from Indiranagar
  Hema    SEDAN  4.80*  AVAILABLE  1020 m from Indiranagar
  Imran   AUTO   4.20*  AVAILABLE  922 m from Indiranagar
  Jyoti   MINI   5.00*  AVAILABLE  12083 m from Indiranagar
  Kavya   MINI   4.50*  AVAILABLE  1749 m from Indiranagar
  Lokesh  MINI   4.95*  AVAILABLE  2786 m from Indiranagar

== 1. Priya requests a MINI: the matcher picks ==
  T-001  Priya  Indiranagar -> Koramangala (5000 m) [MINI]
    matched Farhan[MINI 4.30*] 707 m away   REQUESTED -> MATCHED

== 2. the trip state machine runs to completion ==
    MATCHED -> IN_PROGRESS   driver Farhan is ON_TRIP
    IN_PROGRESS -> COMPLETED   5000 m in 18 min   [standard] fare = Rs.137.00
    final state: COMPLETED  terminal? true

== 3. surge: same code path, 1.80x multiplier ==
  pricing switched to "standard x1.80 surge"
  T-002  Rahul  Indiranagar -> HSR-Layout (8062 m) [MINI]
    matched Kavya[MINI 4.50*] 1749 m away   REQUESTED -> MATCHED
    MATCHED -> IN_PROGRESS   driver Kavya is ON_TRIP
    IN_PROGRESS -> COMPLETED   8062 m in 26 min   [standard x1.80 surge] fare = Rs.345.34
    without surge it would have been Rs.191.86  (+Rs.153.48)
  pricing switched to "standard"

== 4. Sneha cancels after the match ==
  T-003  Sneha  Indiranagar -> HSR-Layout (8062 m) [AUTO]
    matched Imran[AUTO 4.20*] 922 m away   REQUESTED -> MATCHED
    MATCHED -> CANCELLED   "rider changed plans"   fee = Rs.30.00
    Imran released -> AVAILABLE

== 5. nobody can serve this request ==
  ! NO DRIVER - no free SEDAN for Whitefield under "nearest-first within 6 km"
    trip created? false

== 6. illegal transition: start a cancelled trip ==
    IllegalStateException: T-003: cannot move CANCELLED -> IN_PROGRESS (legal from CANCELLED: [])

== 7. same request, different matching rule ==
    nearest-first within 6 km would pick: Ganesh[MINI 4.90*]
    top-rated within 3 km     would pick: Lokesh[MINI 4.95*]
  matcher switched to "top-rated within 3 km"
  T-004  Umesh  Indiranagar -> Koramangala (5000 m) [MINI]
    matched Lokesh[MINI 4.95*] 2786 m away   REQUESTED -> MATCHED
    MATCHED -> IN_PROGRESS   driver Lokesh is ON_TRIP
    IN_PROGRESS -> COMPLETED   5000 m in 15 min   [standard] fare = Rs.132.50

== 8. the board ==
  Farhan  MINI   4.30*  AVAILABLE  5000 m from Indiranagar
  Ganesh  MINI   4.90*  AVAILABLE  2608 m from Indiranagar
  Hema    SEDAN  4.80*  AVAILABLE  1020 m from Indiranagar
  Imran   AUTO   4.20*  AVAILABLE  922 m from Indiranagar
  Jyoti   MINI   5.00*  AVAILABLE  12083 m from Indiranagar
  Kavya   MINI   4.50*  AVAILABLE  8062 m from Indiranagar
  Lokesh  MINI   4.95*  AVAILABLE  5000 m from Indiranagar
  T-001  Priya   COMPLETED   Rs.137.00
  T-002  Rahul   COMPLETED   Rs.345.34
  T-003  Sneha   CANCELLED   -
...
[1 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
