# Choosing a Collection

> Same six entries, three maps, three different orders.

**Difficulty** ★☆☆ · **3 files** · **2 types** · compiles and runs on JDK 25

## The problem

Which collection to reach for, demonstrated by loading identical data into each and printing what comes out.

## What this implementation covers

- HashMap vs LinkedHashMap vs TreeMap ordering
- List scan vs map lookup cost
- An LRU cache built on `LinkedHashMap`

## Class diagram

```mermaid
classDiagram
    direction LR
    class LruCache
    class Request {
        <<record>>
    }
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Ordering is shown side by side**

The three orders from identical input is the fastest way to make the difference stick.

## Run it

```bash
cd concepts/collections-choice
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. same six slots, three maps, three orders ==
  load order   : B3 B2 B1 A3 A2 A1
  HashMap      : [B2, A1, B3, A2, A3, B1]
  LinkedHashMap: [B3, B2, B1, A3, A2, A1]
  TreeMap      : [A1, A2, A3, B1, B2, B3]
== 2. Map: lookup by key, not a scan ==
  list.indexOf("B2")  = 4   (walked 5 entries)
  linked.get("B2")    = Bar  (one hop, any size)
  linked.get("Z9")    = null  (absent is not an error)
== 3. Deque: one type, both disciplines ==
  stack  push x3, pop -> recolour circle, then move circle
  queue  offer x3, poll -> cust-1, then cust-2
== 4. PriorityQueue: next by priority, not next in line ==
  arrival order : floor 1, 9, 6, 4
  car is at floor 5, serving nearest first:
    -> floor 6 (pressed t=7s)  distance 1
    -> floor 4 (pressed t=9s)  distance 1
    -> floor 1 (pressed t=0s)  distance 4
    -> floor 9 (pressed t=2s)  distance 4
== 5. TreeMap: ordered AND range ==
  tiers          : {0=free, 1000=basic, 5000=pro, 20000=enterprise}
  floorKey(7300) : 5000  -> plan pro
  ceilingKey(1200): 5000
  subMap(1000,20000): {1000=basic, 5000=pro}
  firstKey/lastKey : 0 / 20000
== 6. LinkedHashMap: the LRU cache in one override ==
  after put A,B,C : [A, B, C]
  after get(A)    : [B, C, A]   <- A is now youngest
  after put D     : [C, A, D]   <- B evicted, not A
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
