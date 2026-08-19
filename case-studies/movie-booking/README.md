# Movie Ticket Booking

> The concurrency one. 50 threads race for seat A5; exactly one wins.

**Difficulty** ★★★ · **9 files** · **8 types** · compiles and runs on JDK 25 · **Patterns:** State

## The problem

Design seat booking for a cinema show. The interesting requirement is not the catalogue — it is that two users must never both get seat A5, and a hold must expire if the user walks away mid-payment.

## What this implementation covers

- Seat holds with an expiry, then confirmation on payment
- A real 50-thread race for a single seat, with the winner asserted
- Losers being refused at payment time, not silently overwritten
- Seat types and per-type pricing

## Deliberately out of scope

- Real payment processing
- Multi-screen scheduling and showtime management
- Distributed locking across servers — the lock here is in-process on purpose

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Booking
    class BookingService
    class BookingStatus {
        <<enum>>
    }
    class Seat {
        <<record>>
    }
    class SeatLock {
        <<record>>
    }
    class SeatLockProvider
    class SeatType {
        <<enum>>
    }
    class Show
    Booking --> BookingStatus
    BookingService --> Booking
    BookingService --> SeatLockProvider
    SeatLockProvider --> SeatLock
    Show --> Seat
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`SeatLockProvider` is an interface with the locking semantics stated on it**

It is the seam where an in-memory lock would be swapped for Redis. Naming it explicitly is what lets you answer 'how does this work across two servers?' without redesigning.

**The hold is a first-class object with an owner and a deadline**

A boolean `isBooked` cannot express 'held by someone else until 10:04:30', which is the state the whole question turns on.

**The race is in the test, not in prose**

The demo actually spawns the threads and prints how many holds were granted. Claiming thread-safety and demonstrating it are different things.

## Run it

```bash
cd case-studies/movie-booking
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. simple hold and pay ==
  held A6 for asha -> BK-1001 PENDING_PAYMENT Rs.450
  paid? true -> CONFIRMED
== 2. 50 threads race for seat A5 ==
  threads that tried : 50
  holds granted      : 1
  lock holder        : user-3
== 3. the loser cannot pay ==
  someone else pays for A5? false -> EXPIRED
== 4. hold expires after 5 minutes ==
  A5 re-holdable after expiry? true
  new holder         : late-user
  paying after hold expired : false -> EXPIRED
== 5. seat actually sold ==
  held A5 for final-user -> BK-1004
  paid? true -> CONFIRMED
  A6 sold? true | A5 sold? true
  can anyone hold a SOLD seat? false
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
