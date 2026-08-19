# Vending Machine

> The cleanest State machine in the repo — a good first read.

**Difficulty** ★☆☆ · **6 files** · **8 types** · compiles and runs on JDK 25 · **Patterns:** State

## The problem

Design a vending machine: accept coins, select an item, dispense, return change, and refuse everything that does not make sense in the current state.

## What this implementation covers

- Coin insertion and running balance
- Item selection with stock and funds checks
- Dispensing and change return
- A state machine that refuses out-of-order operations

## Deliberately out of scope

- Card payments
- Restocking workflows and telemetry

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Coin {
        <<enum>>
    }
    class DispensingState
    class HasMoneyState
    class IdleState
    class Inventory
    class Item {
        <<record>>
    }
    class VendingMachine
    class VendingState {
        <<interface>>
    }
    VendingState <|.. DispensingState
    VendingState <|.. HasMoneyState
    VendingState <|.. IdleState
    Inventory --> Item
    VendingMachine --> Inventory
    VendingMachine --> Item
    VendingMachine --> VendingState
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`VendingState` is an explicit state machine**

Selecting before paying is refused by the state, not by a scattered set of `if` guards. This is the smallest system in the repo where State clearly beats booleans.

**Money is integer minor units**

Change calculation with `double` produces off-by-one-paise bugs that are invisible until someone counts the till.

## Run it

```bash
cd case-studies/vending-machine
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. select before paying ==   state=IDLE
  ! insert money first
== 2. pay, then buy ==          state=IDLE
  accepted TEN | balance = Rs.10
  accepted TEN | balance = Rs.20
  accepted FIVE | balance = Rs.25
  selected Chips (Rs.20)
  dispensed Chips | change = Rs.5 | Chips left = 1
== 3. not enough money ==       state=IDLE
  accepted TEN | balance = Rs.10
  ! need Rs.15, balance = Rs.10
== 4. change of mind ==         state=HAS_MONEY
  refunded Rs.10
== 5. buy the last cola ==      state=IDLE
  accepted TEN | balance = Rs.10
  accepted FIVE | balance = Rs.15
  selected Cola (Rs.15)
  dispensed Cola | change = Rs.0 | Cola left = 0
== 6. sold out ==               state=IDLE
  accepted TEN | balance = Rs.10
  accepted FIVE | balance = Rs.15
  ! sold out: Cola
  refunded Rs.15
== done ==                      state=IDLE
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
