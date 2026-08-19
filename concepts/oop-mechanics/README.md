# OOP Mechanics

> Overloading vs overriding, access, init order, and the compile errors Java gives you.

**Difficulty** ★★☆ · **10 files** · **32 types** · compiles and runs on JDK 25

## The problem

The Java language mechanics that LLD interviews probe directly: which overload the compiler picks, what dynamic dispatch actually does, constructor and initialiser order, and why multiple class inheritance is refused.

## What this implementation covers

- Overload resolution across int / long / Integer / varargs
- Static type vs runtime type in dispatch
- Access modifiers across packages
- Constructor chaining and initialisation order
- The diamond problem and Java's interface-default resolution

## Class diagram

```mermaid
classDiagram
    direction LR
    class AccessDemo
    class Auditable {
        <<interface>>
    }
    class Bus
    class BusTerminal
    class Channel
    class ContractDemo
    class DiamondDemo
    class DispatchDemo
    class Document {
        <<interface>>
    }
    class ElectricBus
    class EmailChannel
    class Gate
    class InitDemo
    class Meter
    class Notifier
    class OverloadDemo
    class Receipt
    class Retryable {
        <<interface>>
    }
    class Round1
    class Round2
    class Round3
    class Round4
    class SamePackagePeek
    class Signed {
        <<interface>>
    }
    class SmartMeter
    class SmsChannel
    class SmsNotifier
    class Terminal
    class Ticket
    class Timestamped {
        <<interface>>
    }
    class Tram
    class Vehicle
    Vehicle <|-- Bus
    Terminal <|-- BusTerminal
    Bus <|-- ElectricBus
    Channel <|-- EmailChannel
    Terminal <|-- Gate
    Meter <|-- SmartMeter
    Channel <|-- SmsChannel
    Notifier <|-- SmsNotifier
    Vehicle <|-- Tram
    Document <|.. Receipt
    Signed <|.. Receipt
    Timestamped <|.. Receipt
    Auditable <|.. SmsChannel
    Retryable <|.. SmsChannel
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**The `broken/` folder is meant to fail compilation**

Those files are the lesson — each one is a specific compiler error you should be able to predict and explain. They are excluded from the build.

**Every claim is printed by a running program**

Overload resolution is notoriously easy to get wrong from memory.

## Run it

```bash
cd concepts/oop-mechanics
javac -d out $(find src -name '*.java')
java -cp out com.lldc.oop.Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text

---------- A. OVERLOADING - the compiler chooses (lesson 12a) ----------
== 1. same call, four candidates, one winner ==
  fare(5) with int/long/Integer/int...  -> fare(int)
  fare(5) with     long/Integer/int...  -> fare(long)
  fare(5) with          Integer/int...  -> fare(Integer)
  fare(5) with                  int...  -> fare(int...)
== 2. the argument's declared type is what counts ==
  fare(coins)  coins is short  -> fare(int)
  fare(paise)  paise is long   -> fare(long)
  fare(1,2,3)  three arguments -> fare(int...)
  fare(boxed)  boxed is Integer-> fare(Integer)
== 3. the trap: static type wins, even when it is wrong ==
  describe(plate)  declared String -> describe(String)
  describe(same)   declared Object -> describe(Object)
  runtime class of both            -> String
== 4. the same trap, inside the JDK ==
  after ids.remove(1)                   -> [10, 30]
  after ids.remove(Integer.valueOf(30)) -> [10]

---------- B. OVERRIDING - the object chooses (lesson 12a) ----------
== 1. one object, one reference type ==
  declared type : Notifier
  actual object : SmsNotifier
== 2. instance method -> the OBJECT decides ==
  ref.send("delayed")        -> SmsNotifier.send(DELAYED)
== 3. field -> the REFERENCE decides ==
  ref.channel                -> generic
  ((SmsNotifier) ref).channel-> sms
== 4. static method -> the REFERENCE decides ==
  Notifier.tag()             -> Notifier.tag()
  SmsNotifier.tag()          -> SmsNotifier.tag()
== 5. both rules firing in one line ==
  ref.audit("delayed")       -> audit[channel=generic] SmsNotifier.send(DELAYED)

---------- C. INTERFACE vs ABSTRACT CLASS (lesson 10a) ----------
== 1. the abstract class holds STATE ==
  sms #1 -> BAY FULL
  sms #2 -> BAY FREE
  sent counter lives in Channel -> 2
== 2. the interface holds a CONTRACT plus shared behaviour ==
  sms.retryPlan()      -> 3 attempts, doubling backoff
  sms.attempt(3)       -> true
  sms.attempt(4)       -> false
  Retryable.MAX_ATTEMPTS is public static final -> 3
== 3. one superclass, many interfaces ==
  SmsChannel extends Channel   -> true
  SmsChannel implements Retryable -> true
  SmsChannel implements Auditable -> true
  audit: sms sent 2
== 4. an interface with ONE abstract method can be a lambda ==
  Retryable never = n -> false; never.attempt(1) -> false
  never.retryPlan() (inherited default)          -> 3 attempts, doubling backoff
  an abstract class can never be written that way.
== 5. the template method is final, so nobody can break the order ==
  email #1 -> <p>bay full</p>

---------- D. FIVE SHAPES OF INHERITANCE + THE DIAMOND (lesson 11a) ----------
== 1. single: Bus extends Vehicle ==
  new Bus().move()          -> a bus follows a route
...
[53 more lines — run it yourself]
```

</details>

## About `broken/`

The files in `broken/` **do not compile on purpose** — each one is a specific compiler error worth being able to predict. They are excluded from the build.

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
