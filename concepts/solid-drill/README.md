# SOLID Drill

> Five rounds, one principle each, violation and fix side by side.

**Difficulty** ★☆☆ · **6 files** · **29 types** · compiles and runs on JDK 25

## The problem

One runnable drill per SOLID principle. Each round prints the violation's consequence first, then the same scenario after the fix.

## What this implementation covers

- SRP — an invoice class that also formats and persists
- OCP — a shipping calculator that must be edited for every new option
- LSP — a subtype that breaks its parent's contract
- ISP — a fat interface forcing empty implementations
- DIP — a high-level policy nailed to a concrete detail

## Class diagram

```mermaid
classDiagram
    direction LR
    class Account
    class AccountBad
    class BasicPrinter
    class BasicPrinterBad
    class DocScanner {
        <<interface>>
    }
    class ExpressRate
    class FaxUnit {
        <<interface>>
    }
    class FixedDeposit
    class FixedDepositBad
    class InMemoryOrderRepo
    class Invoice {
        <<record>>
    }
    class InvoiceBad
    class InvoiceRenderer
    class InvoiceRepository
    class MultiFunctionDevice {
        <<interface>>
    }
    class MySqlOrderRepo
    class MySqlOrderRepoBad
    class OfficeMachine
    class OrderRepo {
        <<interface>>
    }
    class OrderService
    class OrderServiceBad
    class Printer {
        <<interface>>
    }
    class SameDayRate
    class SavingsAccount
    class Shipping
    class ShippingBad
    class ShippingRate {
        <<interface>>
    }
    class StandardRate
    class Withdrawable {
        <<interface>>
    }
    Account <|-- FixedDeposit
    AccountBad <|-- FixedDepositBad
    Account <|-- SavingsAccount
    Printer <|.. BasicPrinter
    MultiFunctionDevice <|.. BasicPrinterBad
    ShippingRate <|.. ExpressRate
    OrderRepo <|.. InMemoryOrderRepo
    OrderRepo <|.. MySqlOrderRepo
    DocScanner <|.. OfficeMachine
    FaxUnit <|.. OfficeMachine
    Printer <|.. OfficeMachine
    ShippingRate <|.. SameDayRate
    Withdrawable <|.. SavingsAccount
    ShippingRate <|.. StandardRate
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Each principle is shown by its failure, not its definition**

The violated version runs and produces a visibly wrong or brittle result before the fix is introduced.

## Run it

```bash
cd concepts/solid-drill
javac -d out $(find . -name '*.java')
java -cp out DrillDemo
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== round 1 : SRP ==
  INVOICE  Meera  Rs.1180
  [db] INSERT INTO invoices VALUES ('Meera')
== round 2 : OCP ==
  standard : 1000
  express  : 2500
  same day : 9500
== round 3 : LSP ==
  savings balance : 30000
  fd at maturity  : 107000
== round 4 : ISP ==
  printing report.pdf
  scanning contract.pdf
== round 5 : DIP ==
  [mysql] saved ORD-1
  test repo saw 1 order(s), no database needed
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
