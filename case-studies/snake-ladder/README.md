# Snake and Ladder

> A tiny board game whose only real design decision is making the dice injectable.

**Difficulty** ★☆☆ · **9 files** · **9 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design snakes and ladders: a board with jumps, players taking turns, dice rolls, and a winner. Small enough to finish, big enough to show turn handling and testability.

## What this implementation covers

- Board with snakes and ladders as a single `Jump` abstraction
- Turn order and win detection
- Standard, loaded and scripted dice
- A full seeded game printed move by move

## Deliberately out of scope

- Multiple dice variants beyond the three shown
- Networked or persisted games

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Board
    class Dice {
        <<interface>>
    }
    class Game
    class Jump {
        <<record>>
    }
    class LoadedDice
    class Player
    class ScriptedDice
    class StandardDice
    class Turn {
        <<record>>
    }
    Dice <|.. LoadedDice
    Dice <|.. ScriptedDice
    Dice <|.. StandardDice
    Board --> Jump
    Game --> Board
    Game --> Dice
    Game --> Player
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Snakes and ladders are one `Jump` type**

They are the same thing with a different sign. Two classes here is duplication dressed up as domain modelling.

**`Dice` is an interface**

`ScriptedDice` is what makes the game deterministic under test. This is the smallest possible demonstration of dependency injection paying for itself.

## Run it

```bash
cd case-studies/snake-ladder
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Board: 30 squares, 7 jumps
== 1. a full game to a win, two players, dice seeded 42 ==
  dice: 1d6 fair (seeded)
  Asha   rolls 3     0 ->  11   LADDER 3 => 11
  Bruno  rolls 4     0 ->   4
  Asha   rolls 1    11 ->  12
  Bruno  rolls 3     4 ->   7
  Asha   rolls 1    12 ->  13
  Bruno  rolls 2     7 ->   4   LADDER 9 => 14   SNAKE  14 => 4
  Asha   rolls 6    13 ->  19
  Bruno  rolls 3     4 ->   7
  Asha   rolls 2    19 ->  29   LADDER 21 => 29
  Bruno  rolls 6     7 ->  13
  Asha   rolls 3    29 ->  29   OVERSHOOT, stays put
  Bruno  rolls 3    13 ->  16
  Asha   rolls 1    29 ->  30   *** WINS ***
  winner: Asha in 13 turns
== 2. one turn, two jumps: a ladder that drops you on a snake ==
  Asha   rolls 2     7 ->   4   LADDER 9 => 14   SNAKE  14 => 4
== 3. overshoot: you need square 30 exactly ==
  Bruno  rolls 5    28 ->  28   OVERSHOOT, stays put
  Bruno  rolls 4    28 ->  28   OVERSHOOT, stays put
  Bruno  rolls 2    28 ->  30   *** WINS ***
== 4. same game, crooked dice, swapped through the same interface ==
  dice: loaded d6 (70% 6s)
  Asha   rolls 6     0 ->  17   LADDER 6 => 17
  Bruno  rolls 6     0 ->  17   LADDER 6 => 17
  Asha   rolls 6    17 ->  23
  Bruno  rolls 1    17 ->  18
  Asha   rolls 6    23 ->  29
  Bruno  rolls 6    18 ->  12   SNAKE  24 => 12
  Asha   rolls 6    29 ->  29   OVERSHOOT, stays put
  Bruno  rolls 6    12 ->  18
  Asha   rolls 3    29 ->  29   OVERSHOOT, stays put
  Bruno  rolls 6    18 ->  12   SNAKE  24 => 12
  Asha   rolls 1    29 ->  30   *** WINS ***
  winner: Asha in 11 turns  (fair dice took 13)
== 5. four players, same rules, nothing changed but the list ==
  39 turns, winner: Chetan
  final positions: [Asha@29, Bruno@28, Chetan@30, Divya@26]
== 6. a malformed board is refused at construction ==
  rejected: jump chain from square 12 never ends - cycle at square 12
  rejected: two jumps start on square 8: LADDER 8 => 21 and SNAKE 8 => 2
  rejected: jump starts off the board: SNAKE 30 => 12
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
