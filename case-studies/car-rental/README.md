# Car Rental

> Cross-branch pickups, add-on charges, and rates that vary by duration.

**Difficulty** ★★☆ · **9 files** · **21 types** · compiles and runs on JDK 25 · **Patterns:** Strategy, Decorator

## The problem

Design car rental: search a fleet by type and date range at a branch, reserve, add extras, then price the rental on return.

## What this implementation covers

- Fleet search by vehicle type, branch and date range
- Reservations with pickup and drop-off branches that may differ
- Add-on charges (waivers, extras) composed onto the base rate
- Daily/weekly rate strategies

## Deliberately out of scope

- Payments, damage claims and insurance underwriting
- Dynamic pricing and fleet rebalancing

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class AddOn {
        <<enum>>
    }
    class AddOnCharge
    class BaseRental
    class Branch
    class Charge {
        <<interface>>
    }
    class DailyRate
    class DateRange {
        <<record>>
    }
    class FlatAddOn
    class Fleet
    class PerDayAddOn
    class PercentAddOn
    class Pricing {
        <<enum>>
    }
    class RateStrategy {
        <<interface>>
    }
    class RentalService
    class Reservation
    class ReservationStatus {
        <<enum>>
    }
    class ReturnInspection {
        <<record>>
    }
    class Vehicle
    class VehicleClass {
        <<enum>>
    }
    class VehicleStatus {
        <<enum>>
    }
    class WeeklyRate
    AddOnCharge <|-- FlatAddOn
    AddOnCharge <|-- PerDayAddOn
    AddOnCharge <|-- PercentAddOn
    Charge <|.. AddOnCharge
    Charge <|.. BaseRental
    RateStrategy <|.. DailyRate
    RateStrategy <|.. WeeklyRate
    AddOnCharge --> AddOn
    AddOnCharge --> Pricing
    Charge --> DateRange
    Charge --> RateStrategy
    Charge --> VehicleClass
    Fleet --> Branch
    Fleet --> Vehicle
    RentalService --> Fleet
    RentalService --> RateStrategy
    RentalService --> Reservation
    Reservation --> AddOn
    Reservation --> DateRange
    Reservation --> ReservationStatus
    Reservation --> Vehicle
    Vehicle --> VehicleClass
    Vehicle --> VehicleStatus
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`Charge` composes rather than concatenating strings**

The base rate and each add-on are separate charges that sum into a total, so the receipt can itemise without re-deriving anything.

**`RateStrategy` covers duration tiers**

A seven-day rental is not seven daily rentals; the strategy is where that lives.

**Vehicles are searched by type and availability window, not by identity**

Same reasoning as the hotel: booking a category, not a serial number.

## Run it

```bash
cd case-studies/car-rental
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Kaveri Car Rental | rate=daily | branches BLR-AP, BLR-CT (SOUTH) · MUM-AP (WEST)
== 1. search: SUV at BLR-AP, 2026-09-12..2026-09-15 (3d) ==
  free: Ridgeline[KA01-AA-1111] standing at BLR-AP
  free: Ridgeline[KA01-AA-2222] standing at BLR-AP
== 2. a normal rental, with add-ons ==
  R-001  Nikhil  Ridgeline[KA01-AA-1111]  BLR-AP -> BLR-AP  2026-09-12..2026-09-15 (3d)
    SUV x 3d [daily]              Rs.14,400.00
    + damage waiver                Rs.2,592.00
    + child seat                     Rs.750.00
    + GPS unit                       Rs.450.00
    = quoted at booking           Rs.18,192.00
== 3. same class, same dates, wrong city ==
  ! NO STOCK  no SUV at MUM-AP for 2026-09-12..2026-09-15 (3d)  (2 in the fleet, none of them here)
== 4. pick up, then bring it back two days late ==
  R-001  Ridgeline[KA01-AA-1111] leaves BLR-AP  due 2026-09-15 at BLR-AP
  R-001  Ridgeline[KA01-AA-1111] back at BLR-AP on 2026-09-17  fuel 70%  vehicle now AVAILABLE
    late return x 2d @1.5x        Rs.14,400.00
    refuel 20% short               Rs.1,600.00
    = due at return               Rs.16,000.00
    = rental total                Rs.34,192.00
== 5. a second rental that comes back damaged ==
  R-002  Ipsita  Meridian[KA01-BB-3333]  BLR-AP -> BLR-AP  2026-10-02..2026-10-05 (3d)
    SEDAN x 3d [daily]             Rs.9,600.00
    + additional driver              Rs.300.00
    = quoted at booking            Rs.9,900.00
  R-002  Meridian[KA01-BB-3333] leaves BLR-AP  due 2026-10-05 at BLR-AP
  R-002  Meridian[KA01-BB-3333] back at BLR-AP on 2026-10-05  fuel 95%  vehicle now IN_SERVICE
    damage: rear bumper cracked    Rs.8,000.00
    = due at return                Rs.8,000.00
    = rental total                Rs.17,900.00
  SEDANs bookable at BLR-AP next week: 0  (it is back on site, and still not rentable)
== 6. one-way BLR-AP -> BLR-CT: accepted, with a relocation fee ==
  R-003  Rehan  Ridgeline[KA01-AA-2222]  BLR-AP -> BLR-CT  2026-11-01..2026-11-03 (2d)
    SUV x 2d [daily]               Rs.9,600.00
    + GPS unit                       Rs.300.00
    + one-way relocation           Rs.2,500.00
    = quoted at booking           Rs.12,400.00
== 7. one-way BLR-AP -> MUM-AP: refused ==
  ! REFUSED  one-way BLR-AP -> MUM-AP is outside the drop network
== 8. the one-way completes: inventory moved ==
  R-003  Ridgeline[KA01-AA-2222] leaves BLR-AP  due 2026-11-03 at BLR-CT
  R-003  Ridgeline[KA01-AA-2222] back at BLR-CT on 2026-11-03  fuel 100%  vehicle now AVAILABLE
    nothing to settle                  Rs.0.00
    = due at return                    Rs.0.00
    = rental total                Rs.12,400.00
  BLR-AP   Bengaluru   HAT 0 SED 1 SUV 1 VAN 0   on-site 2  (1 in service)
  BLR-CT   Bengaluru   HAT 1 SED 0 SUV 1 VAN 0   on-site 2
  MUM-AP   Mumbai      HAT 1 SED 1 SUV 0 VAN 0   on-site 2
== 9. the same three add-ons, stacked in the other order ==
  waiver innermost : Rs.18,192.00
  waiver outermost : Rs.18,408.00
  difference       : Rs.216.00
== 10. same booking, weekly rate rule ==
  daily  : Rs.48,000.00
  rate rule switched to "weekly"
  R-004  Meera  Ridgeline[KA01-AA-1111]  BLR-AP -> BLR-AP  2026-12-01..2026-12-11 (10d)
    SUV x 10d [weekly]            Rs.43,200.00
    = quoted at booking           Rs.43,200.00
== 11. the vehicle log for the damaged car ==
  - registered at BLR-AP
...
[4 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
