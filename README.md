# Low-Level Design in Java

> 21 LLD interview systems and 9 language drills, in plain Java. Every folder compiles, every folder runs, and every folder prints something that argues for its design.

**302 Java files · 21 systems · 9 drills · no build tool, no dependencies · verified on JDK 25**

Most LLD repositories are class diagrams with the code left as an exercise, or code that has never been run. This one is the opposite: `javac` and `java` on any folder, and the demo walks you through the design decision it exists to make — including the version that gets it wrong, so you can see the difference.

```bash
git clone https://github.com/AnandRochlani/low-level-design-java.git
cd low-level-design-java/case-studies/parking-lot
javac -d out $(find . -name '*.java') && java -cp out Main
```

---

## The 21 systems

| System | What it is really about | Types |
|---|---|---|
| [Amazon-style Shopping](case-studies/amazon-shopping/) ★★★ | Prices freeze and stock is reserved at checkout — the part most implementations skip. | 16 |
| [Chess](case-studies/chess/) ★★★ | The if-else pyramid and the polymorphic version, running side by side and disagreeing. | 20 |
| [Logging Framework](case-studies/logging-framework/) ★★★ | Chain of responsibility for levels, appenders for destinations, and no allocation when a level is off. | 14 |
| [Movie Ticket Booking](case-studies/movie-booking/) ★★★ | The concurrency one. 50 threads race for seat A5; exactly one wins. | 8 |
| [Rate Limiter](case-studies/rate-limiter/) ★★★ | Four algorithms, one interface, and a broken token bucket kept in for contrast. | 11 |
| [Ride Sharing (Uber / Ola)](case-studies/ride-sharing/) ★★★ | Matching and pricing as two independent strategies over one trip lifecycle. | 16 |
| [ATM](case-studies/atm/) ★★☆ | A state machine with a PIN attempt counter and a dispenser that can run out of notes. | 16 |
| [Blackjack](case-studies/blackjack/) ★★☆ | The ace problem: one hand, three totals, and why `Card.value() -> int` is wrong. | 17 |
| [Car Rental](case-studies/car-rental/) ★★☆ | Cross-branch pickups, add-on charges, and rates that vary by duration. | 21 |
| [Elevator System](case-studies/elevator/) ★★☆ | Two schedulers over the same car, printed side by side so you can see FCFS lose. | 11 |
| [Food Delivery (Swiggy / Zomato)](case-studies/food-delivery/) ★★☆ | Restaurant search, cart, and partner assignment with a real distance bound. | 14 |
| [Hotel Management](case-studies/hotel-management/) ★★☆ | You reserve a room *type*, not a room number — which is the whole insight. | 9 |
| [Key-Value Store with Eviction](case-studies/kv-store/) ★★☆ | LRU and FIFO behind one policy interface, plus a decorator that adds thread safety. | 11 |
| [Meeting Scheduler](case-studies/meeting-scheduler/) ★★☆ | Half-open intervals, so back-to-back meetings do not falsely collide. | 15 |
| [Parking Lot](case-studies/parking-lot/) ★★☆ | The classic opener. Two strategies swapped at runtime, and a lot that can actually fill up. | 17 |
| [Restaurant Management](case-studies/restaurant/) ★★☆ | Table states, order lifecycle, listeners for the kitchen, and split billing. | 22 |
| [Splitwise](case-studies/splitwise/) ★★☆ | Three split strategies and a settlement pass that minimises transfers. | 11 |
| [Stack Overflow](case-studies/stack-overflow/) ★★☆ | An event bus where reputation and badges are listeners, not `if` statements in the vote handler. | 20 |
| [Snake and Ladder](case-studies/snake-ladder/) ★☆☆ | A tiny board game whose only real design decision is making the dice injectable. | 9 |
| [Tic Tac Toe](case-studies/tic-tac-toe/) ★☆☆ | Two win-check implementations behind one interface — O(n²) scan vs O(1) counters. | 11 |
| [Vending Machine](case-studies/vending-machine/) ★☆☆ | The cleanest State machine in the repo — a good first read. | 8 |

## The 9 drills

Short, runnable programs for the language mechanics and principles that LLD interviews probe directly.

| Drill | What it shows | Types |
|---|---|---|
| [Choosing a Collection](concepts/collections-choice/) | Same six entries, three maps, three different orders. | 2 |
| [Creational Pattern Selector](concepts/creational-selector/) | Singleton, simple factory, factory method, abstract factory and builder — in one run, so you can compare. | 20 |
| [Exception Design](concepts/exceptions-design/) | A swallowed exception charges a customer and parks their car nowhere. | 11 |
| [Immutability & Defensive Copies](concepts/immutability/) | Two live leaks through a getter, then the fix. | 4 |
| [OOP Mechanics](concepts/oop-mechanics/) | Overloading vs overriding, access, init order, and the compile errors Java gives you. | 32 |
| [Pattern Catalogue](concepts/patterns-catalog/) | The remaining GoF patterns as compact, runnable demos. | 41 |
| [SOLID Drill](concepts/solid-drill/) | Five rounds, one principle each, violation and fix side by side. | 29 |
| [Sealed Types & Exhaustive Switch](concepts/sealed-types/) | A closed type hierarchy the compiler can check for you. | 12 |
| [equals / hashCode Contracts](concepts/equality-contracts/) | `equals` says yes, the HashSet says no — and why. | 5 |

---

## How to use this for an interview

Reading a finished design teaches you much less than rebuilding it. For each system:

1. Read only **The problem** and **Deliberately out of scope** in its README.
2. Close it. Draw your own class diagram, on paper, in ten minutes.
3. Open the diagram in the README and diff it against yours.
4. Read **Design decisions worth defending** — that section is the part an interviewer is actually grading.
5. Run the demo and read the output.

There is a 45-minute walkthrough of the method in [docs/interview-framework.md](docs/interview-framework.md).

## Requirements

A JDK, and nothing else. No Maven, no Gradle, no dependencies — every folder is plain `javac`-able source so you can read it without a build system in the way.

Verified on **JDK 25**. Everything compiles on **JDK 21** except `concepts/sealed-types`, which uses unnamed variables (`case Card _`) and needs **JDK 22+**.

Two folders — `concepts/oop-mechanics/broken/` and `concepts/sealed-types/broken/` — **do not compile on purpose**. Each file there is a specific compiler error worth being able to predict. They are excluded from every build command in this repo.

## Regenerating the docs

Every README, class diagram and captured output in this repository is generated from the sources:

```bash
python3 tools/generate_docs.py
```

The diagrams are parsed out of the `.java` files and the terminal output is captured by actually running each demo, so neither can drift from the code.

## The course

I teach this material in **[Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9)** — the four pillars, the five SOLID principles, eleven design patterns, and four of these systems (Parking Lot, Library, Elevator, Chess) built from a blank page on camera: requirements first, then the diagram, then the code, with the wrong version written first so the fix has something to fix.

This repository is deliberately larger than the course and stands entirely on its own — clone it, run it, and never buy anything. The course is for people who want the reasoning narrated rather than reconstructed from source. There are also free written walkthroughs at [anandrochlani.com](https://anandrochlani.com).

## Licence

MIT — see [LICENSE](LICENSE). Use it in your own prep, teaching or projects.
