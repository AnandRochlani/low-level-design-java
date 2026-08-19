# Elevator System

> Two schedulers over the same car, printed side by side so you can see FCFS lose.

**Difficulty** ★★☆ · **8 files** · **11 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design an elevator that takes hall calls (floor + direction) and car buttons, and decides where to go next. The whole question lives in the scheduling policy, so the design has to make that policy replaceable and observable.

## What this implementation covers

- Hall calls with a direction, plus in-car destination buttons
- Two scheduling strategies — FCFS and LOOK — over the identical request stream
- A time-stepped simulation that prints the car's position each tick
- Requests arriving while the car is already moving

## Deliberately out of scope

- Multiple cars and bank-level dispatch
- Door timing, weight limits, maintenance mode

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Arrival {
        <<record>>
    }
    class CarState {
        <<enum>>
    }
    class Direction {
        <<enum>>
    }
    class ElevatorCar
    class ElevatorSystem
    class FcfsStrategy
    class LookStrategy
    class Request
    class Result {
        <<record>>
    }
    class SchedulingStrategy {
        <<interface>>
    }
    class Source {
        <<enum>>
    }
    SchedulingStrategy <|.. FcfsStrategy
    SchedulingStrategy <|.. LookStrategy
    ElevatorCar --> CarState
    ElevatorCar --> Direction
    ElevatorSystem --> ElevatorCar
    ElevatorSystem --> Request
    ElevatorSystem --> SchedulingStrategy
    Request --> Direction
    Request --> Source
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`SchedulingStrategy` is the only thing that changes between the two runs**

The car, the building and the request stream are identical — so the printed difference is attributable entirely to the policy. That is what makes the demo an argument.

**Requests are values, not callbacks**

A `Request` carries floor and direction. Keeping it dumb lets the strategy re-sort the pending set freely without side effects.

**Simulation time is stepped explicitly**

No sleeping, no wall clock — the run is deterministic and diffable.

## Run it

```bash
cd case-studies/elevator
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Building: floors 0..10, 1 car, parked at 0
Hall calls: 3^ @t0, 9v @t0, 5^ @t1, 7v @t2, 1^ @t3
Boarding:   3->8, 9->1, 5->10, 7->0, 1->6
Legend:     5^ = hall call up, 9v = hall call down, 8* = car button

================================================================
 SCHEDULER: FCFS
================================================================
  t=00  car@ 1  dir=UP    MOVE  0 -> 1               pending=[3^, 9v]
  t=01  car@ 2  dir=UP    MOVE  1 -> 2               pending=[3^, 9v, 5^]
  t=02  car@ 3  dir=UP    MOVE  2 -> 3               pending=[3^, 9v, 5^, 7v]
  t=03  car@ 3  dir=UP    OPEN  served [3^]          pending=[9v, 5^, 7v, 1^]
        passenger boards at 3 and presses 8
  t=04  car@ 4  dir=UP    MOVE  3 -> 4               pending=[9v, 5^, 7v, 1^, 8*]
  t=05  car@ 5  dir=UP    MOVE  4 -> 5               pending=[9v, 5^, 7v, 1^, 8*]
  t=06  car@ 6  dir=UP    MOVE  5 -> 6               pending=[9v, 5^, 7v, 1^, 8*]
  t=07  car@ 7  dir=UP    MOVE  6 -> 7               pending=[9v, 5^, 7v, 1^, 8*]
  t=08  car@ 8  dir=UP    MOVE  7 -> 8               pending=[9v, 5^, 7v, 1^, 8*]
  t=09  car@ 9  dir=UP    MOVE  8 -> 9               pending=[9v, 5^, 7v, 1^, 8*]
  t=10  car@ 9  dir=UP    OPEN  served [9v]          pending=[5^, 7v, 1^, 8*]
        passenger boards at 9 and presses 1
  t=11  car@ 8  dir=DOWN  MOVE  9 -> 8               pending=[5^, 7v, 1^, 8*, 1*]
  t=12  car@ 7  dir=DOWN  MOVE  8 -> 7               pending=[5^, 7v, 1^, 8*, 1*]
  t=13  car@ 6  dir=DOWN  MOVE  7 -> 6               pending=[5^, 7v, 1^, 8*, 1*]
  t=14  car@ 5  dir=DOWN  MOVE  6 -> 5               pending=[5^, 7v, 1^, 8*, 1*]
  t=15  car@ 5  dir=DOWN  OPEN  served [5^]          pending=[7v, 1^, 8*, 1*]
        passenger boards at 5 and presses 10
  t=16  car@ 6  dir=UP    MOVE  5 -> 6               pending=[7v, 1^, 8*, 1*, 10*]
  t=17  car@ 7  dir=UP    MOVE  6 -> 7               pending=[7v, 1^, 8*, 1*, 10*]
  t=18  car@ 7  dir=UP    OPEN  served [7v]          pending=[1^, 8*, 1*, 10*]
        passenger boards at 7 and presses 0
  t=19  car@ 6  dir=DOWN  MOVE  7 -> 6               pending=[1^, 8*, 1*, 10*, 0*]
  t=20  car@ 5  dir=DOWN  MOVE  6 -> 5               pending=[1^, 8*, 1*, 10*, 0*]
  t=21  car@ 4  dir=DOWN  MOVE  5 -> 4               pending=[1^, 8*, 1*, 10*, 0*]
  t=22  car@ 3  dir=DOWN  MOVE  4 -> 3               pending=[1^, 8*, 1*, 10*, 0*]
  t=23  car@ 2  dir=DOWN  MOVE  3 -> 2               pending=[1^, 8*, 1*, 10*, 0*]
  t=24  car@ 1  dir=DOWN  MOVE  2 -> 1               pending=[1^, 8*, 1*, 10*, 0*]
  t=25  car@ 1  dir=DOWN  OPEN  served [1^, 1*]      pending=[8*, 10*, 0*]
        passenger boards at 1 and presses 6
  t=26  car@ 2  dir=UP    MOVE  1 -> 2               pending=[8*, 10*, 0*, 6*]
  t=27  car@ 3  dir=UP    MOVE  2 -> 3               pending=[8*, 10*, 0*, 6*]
  t=28  car@ 4  dir=UP    MOVE  3 -> 4               pending=[8*, 10*, 0*, 6*]
  t=29  car@ 5  dir=UP    MOVE  4 -> 5               pending=[8*, 10*, 0*, 6*]
  t=30  car@ 6  dir=UP    MOVE  5 -> 6               pending=[8*, 10*, 0*, 6*]
  t=31  car@ 7  dir=UP    MOVE  6 -> 7               pending=[8*, 10*, 0*, 6*]
  t=32  car@ 8  dir=UP    MOVE  7 -> 8               pending=[8*, 10*, 0*, 6*]
  t=33  car@ 8  dir=UP    OPEN  served [8*]          pending=[10*, 0*, 6*]
  t=34  car@ 9  dir=UP    MOVE  8 -> 9               pending=[10*, 0*, 6*]
  t=35  car@10  dir=UP    MOVE  9 -> 10              pending=[10*, 0*, 6*]
  t=36  car@10  dir=UP    OPEN  served [10*]         pending=[0*, 6*]
  t=37  car@ 9  dir=DOWN  MOVE  10 -> 9              pending=[0*, 6*]
  t=38  car@ 8  dir=DOWN  MOVE  9 -> 8               pending=[0*, 6*]
  t=39  car@ 7  dir=DOWN  MOVE  8 -> 7               pending=[0*, 6*]
  t=40  car@ 6  dir=DOWN  MOVE  7 -> 6               pending=[0*, 6*]
  t=41  car@ 5  dir=DOWN  MOVE  6 -> 5               pending=[0*, 6*]
  t=42  car@ 4  dir=DOWN  MOVE  5 -> 4               pending=[0*, 6*]
  t=43  car@ 3  dir=DOWN  MOVE  4 -> 3               pending=[0*, 6*]
  t=44  car@ 2  dir=DOWN  MOVE  3 -> 2               pending=[0*, 6*]
  t=45  car@ 1  dir=DOWN  MOVE  2 -> 1               pending=[0*, 6*]
  t=46  car@ 0  dir=DOWN  MOVE  1 -> 0               pending=[0*, 6*]
...
[64 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
