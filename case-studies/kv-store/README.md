# Key-Value Store with Eviction

> LRU and FIFO behind one policy interface, plus a decorator that adds thread safety.

**Difficulty** ★★☆ · **9 files** · **11 types** · compiles and runs on JDK 25 · **Patterns:** Strategy, Decorator

## The problem

Design an in-memory key-value cache with a capacity bound, TTL expiry and a pluggable eviction policy. Then make it safe to share between threads without rewriting it.

## What this implementation covers

- get / put / delete with a capacity bound
- LRU and FIFO eviction behind one interface
- TTL expiry driven by an injectable clock
- Hit/miss/eviction/expiry statistics
- A synchronized decorator that adds locking without touching the core

## Deliberately out of scope

- Persistence and write-ahead logging
- Sharding, replication, cluster membership

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Clock {
        <<interface>>
    }
    class Entry {
        <<record>>
    }
    class EvictionPolicy {
        <<interface>>
    }
    class FifoEvictionPolicy
    class InMemoryKvStore
    class KvStore {
        <<interface>>
    }
    class LruEvictionPolicy
    class ManualClock
    class Node
    class Stats {
        <<record>>
    }
    class SynchronizedKvStore
    EvictionPolicy <|.. FifoEvictionPolicy
    KvStore <|.. InMemoryKvStore
    EvictionPolicy <|.. LruEvictionPolicy
    Clock <|.. ManualClock
    KvStore <|.. SynchronizedKvStore
    InMemoryKvStore --> Clock
    InMemoryKvStore --> EvictionPolicy
    LruEvictionPolicy --> Node
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`SynchronizedKvStore` is a decorator, not a subclass**

The unsynchronized store stays simple and fast; callers that need locking wrap it. This is the cleanest place in the repo to point at the Decorator pattern doing real work.

**`EvictionPolicy` is notified of access, not asked to store data**

The policy tracks order; the map stores entries. Keeping the policy free of the payload is what lets LRU and FIFO share an interface at all.

**`Clock` is an interface with a `ManualClock` implementation**

TTL tests that call `Thread.sleep` are slow and flaky. This one steps time by hand.

## Run it

```bash
cd case-studies/kv-store
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
SessionCache | capacity=3 | policy=LRU | clock=manual
== 1. put and get: a hit and a miss ==
  get(u:alpha)   = "Asha"
  get(u:ghost)   = <empty>
  size=2  hits=1 misses=1 evictions=0 expired=0
== 2. eviction at capacity: the order is the design ==
  after 3 puts   LRU order (newest first): [u:charlie, u:alpha, u:bravo]
  get(u:alpha)   = "Asha"   <- alpha just became the newest
  after get      LRU order (newest first): [u:alpha, u:charlie, u:bravo]
  after put D    LRU order (newest first): [u:delta, u:alpha, u:charlie]
  get(u:bravo)   = <empty>   <- BRAVO was evicted, not ALPHA
  size=3  hits=2 misses=2 evictions=1 expired=0
== 3. TTL: the clock is injected, so expiry is deterministic ==
  t=1000   get(otp:9876) = "441203"
  t=30999  get(otp:9876) = "441203"   <- one ms of life left
  t=31000  get(otp:9876) = <empty>   <- expired on read, not by a timer
  size=0  hits=2 misses=1 evictions=0 expired=1
== 4. same store, different eviction policy ==
  identical script, policy=FIFO
  FIFO order (newest first): [u:delta, u:charlie, u:bravo]
  get(u:alpha)   = <empty>   <- ALPHA evicted; reading it bought nothing
  get(u:bravo)   = "Bilal"   <- BRAVO survived
  zero lines changed in InMemoryKvStore
== 5. six threads, thirty thousand puts ==
  UNSAFE  1 thread(s) threw, first = java.lang.ClassCastException: class java.util.HashMap$Node cannot be cast to class java.util.HashMap$TreeNode (java.util.HashMap$Node and java.util.HashMap$TreeNode are in module java.base of loader 'bootstrap')
          map=16290  list=17267  index=16736  expected=30000
          map == list ? false
  SAFE    no exceptions thrown
          map=30000  list=30000  index=30000  expected=30000
          map == list ? true
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
