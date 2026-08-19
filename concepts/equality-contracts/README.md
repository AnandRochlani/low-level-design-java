# equals / hashCode Contracts

> `equals` says yes, the HashSet says no — and why.

**Difficulty** ★☆☆ · **6 files** · **5 types** · compiles and runs on JDK 25

## The problem

The equals/hashCode contract, shown by breaking it: a class with `equals` but no `hashCode` silently fails in every hash-based collection.

## What this implementation covers

- `equals` without `hashCode` losing lookups in HashSet and HashMap
- The same run with `hashCode` present
- Mutable keys corrupting a map after insertion

## Class diagram

```mermaid
classDiagram
    direction LR
    class BadSeat
    class Booking {
        <<record>>
    }
    class GoodSeat
    class MutableKey
    class Seat {
        <<record>>
    }
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**The failure is printed, not asserted**

`booked.contains(b) = false` right after `a.equals(b) = true` is more memorable than the contract stated in prose.

**The mutable-key case is included**

It is the version of this bug that survives code review, because `hashCode` *is* there.

## Run it

```bash
cd concepts/equality-contracts
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. equals says yes, the HashSet says no ==
  a.equals(b)        = true
  booked.contains(b) = false   <- the bug
  booked after add(b)= [A12, A12]  size=2
  holder.get(b)      = null
== 2. the same run with hashCode() present ==
  c.equals(d)         = true
  booked2.contains(d) = true
  booked2 after add(d)= [A12]  size=1
== 3. the hash codes themselves ==
  bad  a==b values, hashCodes equal? false
  good c==d values, hashCodes equal? true
== 4. a record gets it free ==
  r1.equals(r2)       = true
  hashCodes equal?    = true
  booked3.contains(r2)= true
== 5. a key that moves after it is filed ==
  contains(key) before = true
  contains(key) after setRow("B") = false
  but the set still prints it: [B12]
== 6. Comparable = one natural order ==
  unsorted : [B3, A12, A2, C1]
  sorted   : [A2, A12, B3, C1]
== 7. Comparator = as many orders as the screen needs ==
  natural (id)      : [BK-1/Anand/Rs.450/4s, BK-2/Zoya/Rs.450/1s, BK-3/Meera/Rs.900/2s]
  amount desc, name : [BK-3/Meera/Rs.900/2s, BK-1/Anand/Rs.450/4s, BK-2/Zoya/Rs.450/1s]
  seats asc         : [BK-2/Zoya/Rs.450/1s, BK-3/Meera/Rs.900/2s, BK-1/Anand/Rs.450/4s]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
