# Splitwise

> Three split strategies and a settlement pass that minimises transfers.

**Difficulty** ★★☆ · **12 files** · **11 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design expense sharing for a group: someone pays, the cost is split by some rule, and at the end everyone should settle up in as few transfers as possible.

## What this implementation covers

- Equal, exact-amount and percentage splits
- A running balance sheet across many expenses
- Settlement that reduces the debt graph to a small set of transfers
- Money as integer minor units, never floating point

## Deliberately out of scope

- Currencies and FX
- Payment rails — settlement produces instructions, not transfers

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class BalanceSheet
    class EqualSplit
    class ExactSplit
    class Expense
    class Group
    class Money
    class PercentSplit
    class Split {
        <<record>>
    }
    class SplitStrategy {
        <<interface>>
    }
    class Transaction {
        <<record>>
    }
    class User {
        <<record>>
    }
    SplitStrategy <|.. EqualSplit
    SplitStrategy <|.. ExactSplit
    SplitStrategy <|.. PercentSplit
    BalanceSheet --> User
    Expense --> Split
    Expense --> SplitStrategy
    Expense --> User
    Group --> BalanceSheet
    Group --> Expense
    Group --> User
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`SplitStrategy` returns shares; it never touches balances**

Splitting and bookkeeping are separate responsibilities. A new split rule cannot corrupt the ledger because it has no access to it.

**Exact and percentage splits validate that they sum to the total**

Rounding is where these implementations quietly go wrong; the remainder is assigned deterministically rather than dropped.

**Money is an integer paise/cent value object**

`double` for money is the fastest way to fail this interview.

## Run it

```bash
cd case-studies/splitwise
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
=== Splitwise | group: Goa trip ===
members: Anand, Bhavna, Chirag, Deepa

== 1. EQUAL split ==
  Dinner  Rs.4000.00  paid by Anand  [EQUAL]
  Anand   Rs.1000.00
  Bhavna  Rs.1000.00
  Chirag  Rs.1000.00
  Deepa   Rs.1000.00

== 2. EXACT split ==
  Cab  Rs.1200.00  paid by Bhavna  [EXACT]
  Anand   Rs.300.00
  Bhavna  Rs.200.00
  Chirag  Rs.400.00
  Deepa   Rs.300.00

== 3. PERCENT split ==
  Hotel  Rs.9000.00  paid by Chirag  [PERCENT]
  Anand   Rs.2700.00
  Bhavna  Rs.2700.00
  Chirag  Rs.2250.00
  Deepa   Rs.1350.00

== 4. rounding guard: Rs.100.00 EQUAL among 3 ==
  Anand   Rs.33.34
  Bhavna  Rs.33.33
  Deepa   Rs.33.33
  shares total Rs.100.00 -> no paisa lost

== 5. balance sheet: who owes whom ==
  Bhavna   pays Anand    Rs.700.00
  Anand    pays Chirag   Rs.1700.00
  Deepa    pays Anand    Rs.1000.00
  Bhavna   pays Chirag   Rs.2300.00
  Deepa    pays Bhavna   Rs.300.00
  Deepa    pays Chirag   Rs.1350.00
  -> 6 transactions, Rs.7350.00 moved

== 6. net position ==
  Anand   Rs.0.00
  Bhavna  -Rs.2700.00
  Chirag  +Rs.5350.00
  Deepa   -Rs.2650.00

== 7. simplified settlement ==
  Bhavna   pays Chirag   Rs.2700.00
  Deepa    pays Chirag   Rs.2650.00
  -> 2 transactions, Rs.5350.00 moved

  6 transactions -> 2, everyone ends in the same position
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
