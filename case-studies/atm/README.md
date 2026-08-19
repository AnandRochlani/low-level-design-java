# ATM

> A state machine with a PIN attempt counter and a dispenser that can run out of notes.

**Difficulty** ★★☆ · **9 files** · **16 types** · compiles and runs on JDK 25 · **Patterns:** State

## The problem

Design an ATM: card in, PIN, balance/withdraw/deposit, cash dispensing by denomination, card out — with every operation refused unless the machine is in the right state.

## What this implementation covers

- Card and PIN authentication with a limited attempt count
- Withdrawal, deposit and balance enquiry
- Note-level cash dispensing that can fail on denominations
- State-guarded operations with explicit refusals

## Deliberately out of scope

- Network authorisation against a real bank
- Cheque deposits and receipt printing

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class ATM
    class ATMState {
        <<interface>>
    }
    class Account
    class AuthenticatedState
    class BalanceEnquiry {
        <<record>>
    }
    class Bank
    class Card {
        <<record>>
    }
    class CardInsertedState
    class CashDispenser
    class Deposit {
        <<record>>
    }
    class DispensingState
    class IdleState
    class Money
    class Result {
        <<record>>
    }
    class Transaction {
        <<interface>>
    }
    class Withdraw {
        <<record>>
    }
    ATMState <|.. AuthenticatedState
    Transaction <|.. BalanceEnquiry
    ATMState <|.. CardInsertedState
    Transaction <|.. Deposit
    ATMState <|.. DispensingState
    ATMState <|.. IdleState
    Transaction <|.. Withdraw
    ATM --> ATMState
    ATM --> Bank
    ATM --> Card
    ATM --> CashDispenser
    ATM --> Transaction
    Bank --> Account
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**The state machine is the design**

Every refusal in the demo output is the state rejecting an operation, not a validation helper. That is what makes the flow auditable.

**The dispenser can fail even when the balance is sufficient**

Asking for ₹1,300 from a machine with only ₹500 and ₹2,000 notes fails, and it fails for a different reason than insufficient funds. Conflating the two is the common bug.

**PIN attempts are counted on the card, not the session**

Which is why re-inserting the card does not reset them.

## Run it

```bash
cd case-studies/atm
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
ATM-01 loaded: 2000x5, 500x5, 200x5, 100x5 = Rs.14,000
== 1. try to bank with no card ==       state=IDLE
  ! insert a card first
== 2. card in, wrong PIN, right PIN ==   state=IDLE
  card accepted: ****1234 (Anand)
    [IDLE -> CARD_INSERTED]
  ! enter your PIN first
  ! wrong PIN | attempts left = 2
  PIN ok | welcome, Anand
    [CARD_INSERTED -> AUTHENTICATED]
== 3. withdraw Rs.6,700 ==              state=AUTHENTICATED
  > WITHDRAW Rs.6,700
    [AUTHENTICATED -> DISPENSING]
  dispensed Rs.6,700 as 3 x Rs.2000 + 1 x Rs.500 + 1 x Rs.200 | balance = Rs.38,300
    [DISPENSING -> AUTHENTICATED]
== 4. withdraw Rs.60,000 ==             state=AUTHENTICATED
  > WITHDRAW Rs.60,000
    [AUTHENTICATED -> DISPENSING]
  ! insufficient balance | you have Rs.38,300
    [DISPENSING -> AUTHENTICATED]
== 5. withdraw Rs.1,250 ==              state=AUTHENTICATED
  > WITHDRAW Rs.1,250
    [AUTHENTICATED -> DISPENSING]
  ! amount must be a positive multiple of Rs.100
    [DISPENSING -> AUTHENTICATED]
== 6. withdraw Rs.9,000 ==              state=AUTHENTICATED
  > WITHDRAW Rs.9,000
    [AUTHENTICATED -> DISPENSING]
  ! this machine cannot dispense Rs.9,000 | notes on hand: 2000x2, 500x4, 200x4, 100x5 = Rs.7,300
    [DISPENSING -> AUTHENTICATED]
== 7. deposit Rs.5,000 ==               state=AUTHENTICATED
  > DEPOSIT Rs.5,000
    [AUTHENTICATED -> DISPENSING]
  accepted Rs.5,000 | balance = Rs.43,300
    [DISPENSING -> AUTHENTICATED]
== 8. balance enquiry ==                state=AUTHENTICATED
  > BALANCE ENQUIRY
    [AUTHENTICATED -> DISPENSING]
  balance = Rs.43,300
    [DISPENSING -> AUTHENTICATED]
== 9. take the card back ==             state=AUTHENTICATED
  session ended, card returned: ****1234
    [AUTHENTICATED -> IDLE]
  ! insert a card first
== done ==                              state=IDLE
cash left in ATM-01: 2000x2, 500x4, 200x4, 100x5 = Rs.7,300
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
