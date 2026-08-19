# Immutability & Defensive Copies

> Two live leaks through a getter, then the fix.

**Difficulty** ★☆☆ · **5 files** · **4 types** · compiles and runs on JDK 25 · **Patterns:** Value Object

## The problem

An 'immutable' class that hands out its internal collection is not immutable. This shows both directions of the leak actually mutating state, then the copy-in/copy-out fix.

## What this implementation covers

- A getter leak: caller clears the internal list
- A constructor leak: caller mutates the list they passed in
- Copy-in, unmodifiable-out as the fix
- An immutable money value object

## Class diagram

```mermaid
classDiagram
    direction LR
    class LeakyPlaylist
    class Money {
        <<record>>
    }
    class MutableTally
    class SafePlaylist
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**The leaks are demonstrated, not described**

The demo prints the playlist changing size with nobody calling a setter.

## Run it

```bash
cd concepts/immutability
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. the leak, live ==
  playlist  : [Intro, Chorus, Outro]  size=3
  caller did: tracks().clear(); tracks().add("Advert")
  playlist  : [Advert]  size=1
== 2. the other end of the same leak ==
  playlist  : [A, B]
  playlist  : [A, B, Sneaked in later]   <- nobody called a setter
== 3. the fix: copy in, unmodifiable out ==
  playlist  : [A, B]   <- caller's later add ignored
  tracks().clear() -> UnsupportedOperationException (message: null)
== 4. change without mutation ==
  v1 : [Intro]
  v2 : [Intro, Chorus]
  v1 unchanged after v2 was built = true
== 5. why concurrency gets easy ==
  mutable  : expected 200000 paise, got 143075 paise
  immutable: expected Rs.2000.00, got Rs.2000.00
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
