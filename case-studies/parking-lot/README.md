# Parking Lot

> The classic opener. Two strategies swapped at runtime, and a lot that can actually fill up.

**Difficulty** ★★☆ · **18 files** · **17 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design a parking lot that issues a ticket when a vehicle arrives, finds it a spot that actually fits, prices the stay on exit, and frees the spot. The interview question has no natural edge — every feature is plausibly in scope — so the design work is mostly deciding what to leave out.

## What this implementation covers

- Multiple floors, each with typed spots (motorcycle / compact / large)
- Spot allocation by size with fallback to a larger spot when the exact size is full
- Ticketing on entry, priced receipt on exit, spot released back to the floor
- Pricing and allocation both swappable while the lot is running
- A genuinely full lot: entry is refused rather than silently mis-parked

## Deliberately out of scope

- Payment gateways — payment is a black box that returns success
- Reservations and holds (that is a scheduling problem, not a parking one)
- Multi-lot hierarchies, boom gates, cameras, sensors

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Bike
    class Car
    class Entrance
    class ExitGate
    class FlatPricing
    class Floor
    class HourlyPricing
    class NearestFirstAllocation
    class ParkingLot
    class ParkingSpot
    class PricingStrategy {
        <<interface>>
    }
    class Receipt {
        <<record>>
    }
    class SpotAllocationStrategy {
        <<interface>>
    }
    class SpotType {
        <<enum>>
    }
    class Ticket
    class Truck
    class Vehicle
    Vehicle <|-- Bike
    Vehicle <|-- Car
    Vehicle <|-- Truck
    PricingStrategy <|.. FlatPricing
    PricingStrategy <|.. HourlyPricing
    SpotAllocationStrategy <|.. NearestFirstAllocation
    Entrance --> ParkingLot
    ExitGate --> ParkingLot
    Floor --> ParkingSpot
    HourlyPricing --> SpotType
    ParkingLot --> Floor
    ParkingLot --> PricingStrategy
    ParkingLot --> SpotAllocationStrategy
    ParkingLot --> Ticket
    ParkingSpot --> SpotType
    ParkingSpot --> Vehicle
    Ticket --> ParkingSpot
    Ticket --> Vehicle
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Pricing is a `PricingStrategy`, not an `if` on a rate type**

`HourlyPricing` and `FlatPricing` are interchangeable at runtime — the demo swaps them mid-run and the lot does not notice. Adding weekend pricing is a new class, not an edit to `ParkingLot`.

**Allocation is a separate strategy from pricing**

`SpotAllocationStrategy` answers *where*, `PricingStrategy` answers *how much*. Fusing them is the most common mistake in this question — they change for different reasons.

**`Vehicle` is a small hierarchy, `SpotType` is an enum**

Vehicles differ in behaviour (what fits them); spot sizes are a closed set of labels. Making both class hierarchies doubles the code and buys nothing.

**Entry returns `Optional<Ticket>`**

A full lot is a normal outcome, not an exception. The caller is forced to handle it.

## Run it

```bash
cd case-studies/parking-lot
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Skyline Mall | allocation=nearest-first | pricing=hourly
== 1. a car arrives ==
  T-001  Car[MH01-AA-1111] -> F1-C1 (COMPACT)  via Gate-A  at 09:00
== 2. a truck arrives ==
  T-002  Truck[MH01-TT-9999] -> F1-L1 (LARGE)  via Gate-B  at 09:15
== 3. a bike takes the bike spot ==
  T-003  Bike[MH02-BB-2222] -> F1-M1 (MOTORCYCLE)  via Gate-A  at 09:30
== 4. next bike: floor 1 bike spot full, go up ==
  T-004  Bike[MH02-BB-3333] -> F2-M1 (MOTORCYCLE)  via Gate-B  at 09:45
== 5. fallback: no bike spots left, take a compact ==
  T-005  Bike[MH02-BB-4444] -> F1-C2 (COMPACT)  via Gate-A  at 10:00
== 6. second truck: nothing large is free ==
  ! FULL - no free [LARGE] spot for Truck[MH01-TT-8888]
  ticket issued? false
== 7. occupancy ==
  F1  M 1/1  C 2/2  L 1/1
  F2  M 1/1  C 0/1
  open tickets: [T-001, T-002, T-003, T-004, T-005]
== 8. car exits, hourly pricing ==
  T-001  Car[MH01-AA-1111] out of F1-C1  stayed 150 min  [hourly]  fee = Rs.120
== 9. same lot, different pricing rule ==
  pricing switched to "flat"
  T-002  Truck[MH01-TT-9999] out of F1-L1  stayed 225 min  [flat]  fee = Rs.50
== 10. the refused truck tries again ==
  T-006  Truck[MH01-TT-8888] -> F1-L1 (LARGE)  via Gate-B  at 13:05
== 11. occupancy ==
  F1  M 1/1  C 1/2  L 1/1
  F2  M 1/1  C 0/1
  open tickets: [T-003, T-004, T-005, T-006]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
