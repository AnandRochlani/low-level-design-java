# Sealed Types & Exhaustive Switch

> A closed type hierarchy the compiler can check for you.

**Difficulty** ★★☆ · **8 files** · **12 types** · compiles and runs on JDK 25

## The problem

Sealed interfaces let you model a closed set of alternatives — payment methods, order states — and get a compile error when a switch forgets one.

## What this implementation covers

- A sealed `PaymentMethod` with a fixed permits list
- Exhaustive switch with no default clause
- State modelling with sealed types
- A non-exhaustive switch kept as a deliberate compile failure

## Class diagram

```mermaid
classDiagram
    direction LR
    class Cancelled {
        <<record>>
    }
    class Card {
        <<record>>
    }
    class Cash {
        <<record>>
    }
    class Delivered {
        <<record>>
    }
    class Draft {
        <<record>>
    }
    class Fees
    class NetBanking {
        <<record>>
    }
    class OrderState {
        <<interface>>
    }
    class PaymentMethod {
        <<interface>>
    }
    class Placed {
        <<record>>
    }
    class Shipped {
        <<record>>
    }
    class Upi {
        <<record>>
    }
    OrderState <|.. Cancelled
    PaymentMethod <|.. Card
    PaymentMethod <|.. Cash
    OrderState <|.. Delivered
    OrderState <|.. Draft
    PaymentMethod <|.. NetBanking
    OrderState <|.. Placed
    OrderState <|.. Shipped
    PaymentMethod <|.. Upi
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**No `default` clause on purpose**

A default would silence exactly the error you want. Adding a new payment method should break the build in every place that must handle it.

**This folder needs JDK 22+**

It uses unnamed variables (`case Card _`), which are preview in 21 and final in 22. Everything else in the repo compiles on 21.

## Run it

```bash
cd concepts/sealed-types
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. the closed set ==
  permits Card
  permits Upi
  permits Cash
  permits NetBanking
== 2. exhaustive switch, no default ==
  HDFC card ****4412       paid Rs.2500.00 fee Rs.0.00
  ICICI card ****9080      paid Rs.2500.00 fee Rs.25.00
  UPI anand@okaxis         paid Rs.450.00  fee Rs.0.00
  cash                     paid Rs.120.00  fee Rs.0.00
  SBI net banking          paid Rs.9000.00 fee Rs.5.00
== 3. states as a sealed set ==
  Draft       Cart is still open                           refundable=false
  Placed      Order ORD-7781 placed                        refundable=true
  Shipped     Order ORD-7781 shipped, track BLR-991        refundable=true
  Delivered   Order ORD-7781 delivered on 2026-08-01       refundable=false
  Cancelled   Order ORD-7782 cancelled: out of stock       refundable=false
```

</details>

## About `broken/`

The files in `broken/` **do not compile on purpose** — each one is a specific compiler error worth being able to predict. They are excluded from the build.

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
