# Restaurant Management

> Table states, order lifecycle, listeners for the kitchen, and split billing.

**Difficulty** ★★☆ · **10 files** · **22 types** · compiles and runs on JDK 25 · **Patterns:** State, Observer, Strategy

## The problem

Design restaurant operations: seat parties at tables, take orders, fire them to the kitchen, and produce a bill that can be split.

## What this implementation covers

- Table states (free / held for a reservation / seated) with guarded transitions
- Reservations that block walk-ins on a held table
- Order lifecycle with listeners notified on change
- Billing with split policies

## Deliberately out of scope

- Inventory depletion and supplier ordering
- Staff scheduling and payroll

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Bill {
        <<record>>
    }
    class BySeatSplit
    class Charge {
        <<record>>
    }
    class Course {
        <<enum>>
    }
    class DiningTable
    class EqualSplit
    class KitchenDisplay
    class KitchenTicket {
        <<record>>
    }
    class LineState {
        <<enum>>
    }
    class MenuItem {
        <<record>>
    }
    class OpenState
    class Order
    class OrderLine
    class OrderListener {
        <<interface>>
    }
    class OrderState {
        <<interface>>
    }
    class Restaurant
    class ServerHandheld
    class ServingState
    class SettledState
    class Share {
        <<record>>
    }
    class SplitPolicy {
        <<interface>>
    }
    class TableState {
        <<enum>>
    }
    SplitPolicy <|.. BySeatSplit
    SplitPolicy <|.. EqualSplit
    OrderListener <|.. KitchenDisplay
    OrderState <|.. OpenState
    OrderListener <|.. ServerHandheld
    OrderState <|.. ServingState
    OrderState <|.. SettledState
    DiningTable --> TableState
    Order --> OrderLine
    Order --> OrderListener
    Order --> OrderState
    OrderLine --> LineState
    OrderLine --> MenuItem
    Restaurant --> DiningTable
    Restaurant --> MenuItem
    Restaurant --> Order
    Restaurant --> OrderListener
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**A table that is FREE cannot have an order**

The demo attempts it and prints the refusal. Modelling table state properly removes a whole class of impossible data.

**`OrderListener` decouples the kitchen from the order**

The order does not know a kitchen display exists; it announces state changes.

**`SplitPolicy` is pluggable**

Split-by-head and split-by-item are different rules over the same bill.

## Run it

```bash
cd case-studies/restaurant
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Chowk & Co · Koramangala
== 1. reservation, then a walk-in that has to be refused ==
  free tables for a party of 4: [T7]
  ! refused: cannot seat walk-in at T4: held for Kapoor
== 2. the reserved party arrives and is seated ==
  floor: T1[2p FREE]  T4[4p SEATED]  T7[6p FREE]
== 3. open an order (a table nobody sits at cannot have one) ==
  ! refused: cannot open an order on T7: it is FREE
  ORD-001 table=T4 party=4 state=OPEN lines=0
== 4. starters, per seat ==
  [KITCHEN/HOT-PASS] ticket #1  table T4  STARTERS
        2x Paneer Tikka   (seat 1)
        1x Rasam Shot   (seat 2)
        1x Rasam Shot   (seat 3)
  [PAGER/Meera] STARTERS fired for table T4 (3 lines)
  state -> SERVING
== 5. mains, added AFTER the order was created ==
  [KITCHEN/HOT-PASS] ticket #2  table T4  MAINS
        1x Dal Bukhara   (seat 1)
        1x Lamb Rogan Josh   (seat 4)
        4x Butter Naan   (seat 1)
  [PAGER/Meera] MAINS fired for table T4 (3 lines)
== 6. bill as of right now (a projection, not a stored number) ==
  total = Rs.2401.25
== 7. the rogan josh comes back cold: comp it ==
  same Order object, recomputed bill = Rs.1754.45   (was Rs.2401.25)
== 8. a late dessert, mid-meal, on a SERVING order ==
  [KITCHEN/HOT-PASS] ticket #3  table T4  DESSERTS
        2x Gulab Jamun   (seat 3)
  [PAGER/Meera] DESSERTS fired for table T4 (1 line)
== 9. the itemized bill ==
  ---- BILL ORD-001  table T4 ----
   #1   s1   2x Paneer Tikka       Rs.640.00
   #2   s2   1x Rasam Shot          Rs.89.50
   #3   s3   1x Rasam Shot          Rs.89.50
   #4   s1   1x Dal Bukhara        Rs.380.00
   #5   s4   1x Lamb Rogan Josh      Rs.0.00   COMPED (sent back cold)
   #6   s1   4x Butter Naan        Rs.320.00
   #7   s3   2x Gulab Jamun        Rs.280.00
   subtotal                       Rs.1799.00
   service charge 10%              Rs.179.90
   GST 5%                           Rs.98.95
   TOTAL                          Rs.2077.85
== 10. equal split, two payers ==
  policy = equal/2
   Kapoor  Rs.1038.93   [1/2 + 1p rounding]
   Rhea    Rs.1038.92   [1/2]
   shares add up to Rs.2077.85  == bill total? true
== 11. itemized split, same bill, same order ==
  policy = itemized/by-seat
   Kapoor  Rs.1651.08   [food Rs.1429.50 + share of tax + 1p rounding]
   Rhea     Rs.426.77   [food Rs.369.50 + share of tax]
   shares add up to Rs.2077.85  == bill total? true
== 12. settle and clear the table ==
  order state -> SETTLED
  floor: T1[2p FREE]  T4[4p FREE]  T7[6p FREE]
== 13. failure: add an item to a settled order ==
  ! cannot add Gulab Jamun (D1) to order ORD-001: it is SETTLED
== 14. failure: comp something after the money is taken ==
  ! cannot comp line #1 on order ORD-001: it is SETTLED -- reverse the payment instead
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
