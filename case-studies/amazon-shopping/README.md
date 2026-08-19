# Amazon-style Shopping

> Prices freeze and stock is reserved at checkout — the part most implementations skip.

**Difficulty** ★★★ · **12 files** · **16 types** · compiles and runs on JDK 25 · **Patterns:** State

## The problem

Design an e-commerce flow: catalogue, cart, checkout, inventory reservation and order lifecycle, with two customers competing for the last unit.

## What this implementation covers

- Catalogue with sellers and stock levels
- Carts per customer with subtotals
- Checkout that freezes prices and reserves units for a hold window
- Order state machine through payment and fulfilment
- Two customers racing for the last unit in stock

## Deliberately out of scope

- Real payment processing — the gateway is a stub
- Shipping, returns and refunds
- Recommendations and search ranking

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class CardGateway
    class Cart
    class Catalog
    class Inventory
    class InventoryItem {
        <<record>>
    }
    class Money
    class Order
    class OrderLine {
        <<record>>
    }
    class OrderState {
        <<enum>>
    }
    class PaymentGateway {
        <<interface>>
    }
    class Product
    class Reservation
    class Result {
        <<record>>
    }
    class ShopService
    class Transition {
        <<record>>
    }
    class Trigger {
        <<enum>>
    }
    PaymentGateway <|.. CardGateway
    Catalog --> Product
    Inventory --> Reservation
    Order --> OrderLine
    Order --> OrderState
    OrderState --> Transition
    ShopService --> Catalog
    ShopService --> Inventory
    ShopService --> Order
    ShopService --> PaymentGateway
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Checkout snapshots the price onto the order line**

If the seller changes the price mid-checkout, the customer pays what they were shown. Reading price from the product at payment time is a real bug, and the demo exercises it.

**Stock is *reserved*, not decremented at add-to-cart**

Reservation with an expiry is what stops one abandoned cart from making an item permanently unbuyable.

**`OrderState` transitions are explicit**

Shipping an unpaid order is refused by the model.

## Run it

```bash
cd case-studies/amazon-shopping
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Amazon Shopping | products=4 | gateway=card | checkout hold=90s
== 1. browse the catalog ==
  P-1  Aura ANC Headphones        Rs.8999.00  seller=S-1  in stock 4
  P-4  Tarang Bluetooth Speaker   Rs.2499.00  seller=S-3  in stock 1
== 2. two customers fill their carts ==
  anaya   cart: P-1 x1, P-3 x1     subtotal Rs.10298.00
  rohit   cart: P-1 x1             subtotal Rs.8999.00
== 3. anaya checks out: prices freeze, units are reserved ==
  A-1001 PLACED  total Rs.10298.00
    P-1  Aura ANC Headphones        1 x Rs.8999.00  = Rs.8999.00
    P-3  Lumen Desk Lamp            1 x Rs.1299.00  = Rs.1299.00
    held RSV-1: P-1 x1 [P-1/BLR/1], P-3 x1 [P-3/NCR/1]
    stock  P-1=3  P-2=6  P-3=1  P-4=1
    anaya cart after checkout: (empty)
== 4. seller S-1 raises the price of P-1 ==
    catalog  P-1 is now Rs.9999.00
    order A-1001 total Rs.10298.00   <- UNCHANGED, the line copied the price
    rohit's cart subtotal Rs.9999.00  <- CHANGED, the cart reads the live price
== 5. payment succeeds; the order walks the state machine ==
    charge Rs.10298.00 -> approved=true ref=TXN-1
    A-1001 is now PAID; reservation confirmed, units have left the warehouse
    history [PLACED, PAID by GATEWAY, SHIPPED by WAREHOUSE, DELIVERED by COURIER]
== 6. rohit checks out — at the NEW price ==
  A-1002 PLACED  total Rs.9999.00
    P-1  Aura ANC Headphones        1 x Rs.9999.00  = Rs.9999.00
    stock  P-1=2  P-2=6  P-3=1  P-4=1
== 7. two illegal moves, refused by the table ==
    the lifecycle table:
      PLACED    -> PAID      by [GATEWAY]
      PLACED    -> CANCELLED by [CUSTOMER, SYSTEM]
      PAID      -> SHIPPED   by [WAREHOUSE]
      PAID      -> CANCELLED by [CUSTOMER]
      SHIPPED   -> DELIVERED by [COURIER]
      DELIVERED -> RETURNED  by [CUSTOMER]
    customer cancels a DELIVERED order:
      ! refused: A-1001: DELIVERED -> CANCELLED is not a legal transition (legal from DELIVERED: [RETURNED])
    customer marks their own order PAID:
      ! refused: A-1002: PLACED -> PAID may be triggered by [GATEWAY], not by CUSTOMER
== 8. rohit cancels before paying: the held units go back ==
    A-1002 CANCELLED  terminal=true
    stock  P-1=3  P-2=6  P-3=1  P-4=1
== 9. the last unit: two checkouts at the same instant ==
    P-4 on the shelf before: 1   buyers: 2
    orders placed     = 1
    out of stock      = 1
    P-4 available now = 0
    (no exception, no oversell, no negative stock)
== 10. the winner never pays: the hold expires ==
    sweeper at t=215s cancelled [A-1003] by SYSTEM
    P-4 available now = 1
    A-1004 PAID  Rs.2499.00  <- the unit sold to the next customer
== 11. anaya returns the delivered order ==
    A-1001 RETURNED  refund Rs.10298.00 ref=RFD-3
    refunded at the FROZEN price, not today's Rs.9999.00
    history [PLACED, PAID by GATEWAY, SHIPPED by WAREHOUSE, DELIVERED by COURIER, RETURNED by CUSTOMER]
    stock  P-1=4  P-2=6  P-3=2  P-4=0
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
