# Food Delivery (Swiggy / Zomato)

> Restaurant search, cart, and partner assignment with a real distance bound.

**Difficulty** ★★☆ · **12 files** · **14 types** · compiles and runs on JDK 25 · **Patterns:** Strategy, State

## The problem

Design food delivery: browse nearby restaurants, build an order from a menu, then assign a delivery partner and move the order through its lifecycle.

## What this implementation covers

- Location-bounded restaurant search
- Menus, cart building and order totals
- Partner assignment with a maximum distance, and what happens when nobody is in range
- The order status lifecycle end to end

## Deliberately out of scope

- Payments and refunds
- Live tracking and route optimisation
- Ratings and reviews

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Cancellation {
        <<record>>
    }
    class Customer {
        <<record>>
    }
    class DeliveryPartner
    class FoodDeliveryService
    class Line {
        <<record>>
    }
    class Location {
        <<record>>
    }
    class MenuItem {
        <<record>>
    }
    class Money
    class NearestFreePartner
    class Order
    class OrderStatus {
        <<enum>>
    }
    class PartnerAssignment {
        <<interface>>
    }
    class Party {
        <<enum>>
    }
    class Restaurant
    PartnerAssignment <|.. NearestFreePartner
    DeliveryPartner --> Location
    FoodDeliveryService --> DeliveryPartner
    FoodDeliveryService --> Order
    FoodDeliveryService --> PartnerAssignment
    FoodDeliveryService --> Restaurant
    Order --> Customer
    Order --> DeliveryPartner
    Order --> Line
    Order --> OrderStatus
    Order --> Restaurant
    Restaurant --> Location
    Restaurant --> MenuItem
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`PartnerAssignment` is a strategy with a stated distance bound**

The demo includes an order with no partner in range, which is the case naive implementations forget until it happens in production.

**Money is a value object shared across the module**

Order totals, item prices and charges all use it, so rounding happens in exactly one place.

**Order status is an enum with guarded transitions**

Delivery cannot precede pickup, and the code enforces it rather than trusting callers.

## Run it

```bash
cd case-studies/food-delivery
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Nibble | assignment=nearest-free (<=8km)

== 1. Meera browses, 5 km around Indiranagar ==
  Anna Idli House     2 km   prep 12 min
      [v] Ghee Podi Idli            Rs.140.00
      [v] Filter Coffee             Rs.40.00
  Biryani Junction    2 km   prep 25 min
      [n] Hyderabadi Dum Biryani    Rs.320.00
      [v] Veg Biryani               Rs.240.00

== 2. happy path: place -> accept -> assign -> pick up -> deliver ==
  ORD-001  2x Ghee Podi Idli, 1x Filter Coffee  total Rs.320.00  status=PLACED
  gate 1 (restaurant): ACCEPTED   kitchen now 1/2
  gate 2 (platform):   ASSIGNED to Iqbal (1 km from kitchen)
  ETA 16 min -> 19:18
  final status=DELIVERED   kitchen now 0/2   Iqbal is free @ Indiranagar
  audit trail for ORD-001:
      19:00  PLACED by CUSTOMER
      19:01  ACCEPTED by RESTAURANT
      19:02  ASSIGNED by PLATFORM
      19:12  PICKED_UP by PARTNER
      19:18  DELIVERED by PARTNER

== 3. gate 1 fails: the kitchen is full ==
  ORD-002  Kabir -> Biryani Junction  status=ASSIGNED  partner=Sunita   kitchen 1/1
  ORD-003  Meera -> Biryani Junction  gate 1: REJECTED - kitchen full (1/1 orders cooking)
  status=REJECTED  refund Rs.480.00  (no partner was ever looked for)

== 4. gate 2 fails: restaurant said yes, nobody can carry it ==
  ORD-004  gate 1: ACCEPTED   kitchen 1/2
  gate 2: NO PARTNER within 8 km
      Iqbal   free @ Indiranagar    15 km from the kitchen
      Sunita  busy on ORD-002       12 km from the kitchen
      Vikram  free @ HSR Layout     10 km from the kitchen
  status=UNFULFILLED   kitchen rolled back to 0/2   refund Rs.500.00
  audit trail for ORD-004:
      20:00  PLACED by CUSTOMER
      20:01  ACCEPTED by RESTAURANT
      20:02  UNFULFILLED by PLATFORM

== 5. cancellation AFTER the kitchen started ==
  ORD-005  total Rs.470.00   status=ASSIGNED   partner=Vikram   kitchen 1/3
  Meera cancels at 20:15
  fee Rs.141.00 kept (food was cooking)   refund Rs.329.00
  status=CANCELLED   kitchen rolled back to 0/3   Vikram is free @ HSR Layout
  audit trail for ORD-005:
      20:10  PLACED by CUSTOMER
      20:11  ACCEPTED by RESTAURANT
      20:12  ASSIGNED by PLATFORM
      20:15  CANCELLED by CUSTOMER

== 6. the table refuses the wrong party ==
  X    partner tries to accept for the restaurant
       ORD-006: PARTNER may not move PLACED -> ACCEPTED -- that transition belongs to RESTAURANT
  X    customer tries to accept their own order
       ORD-006: CUSTOMER may not move PLACED -> ACCEPTED -- that transition belongs to RESTAURANT
  X    partner tries to skip straight to pick-up
       ORD-006: PLACED -> PICKED_UP is not a legal move (legal here: [ACCEPTED, REJECTED, CANCELLED])
  OK   customer cancels while still PLACED
  ORD-006 status=CANCELLED   cancellation fee Rs.0.00
...
[12 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
