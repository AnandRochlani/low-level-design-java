# Tic Tac Toe

> Two win-check implementations behind one interface — O(n²) scan vs O(1) counters.

**Difficulty** ★☆☆ · **9 files** · **11 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design tic-tac-toe: board, moves, win and draw detection. The design interest is entirely in how you detect a win, and whether that choice is swappable.

## What this implementation covers

- N×N board with move validation
- Two `WinChecker` implementations: full scan and incremental counters
- Draw detection
- Pluggable move strategies for automated play

## Deliberately out of scope

- Minimax or any real AI
- Persistence and networked play

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class BlockingBot
    class Board
    class CounterWinChecker
    class Game
    class Mark {
        <<enum>>
    }
    class MoveResult {
        <<record>>
    }
    class MoveStatus {
        <<enum>>
    }
    class MoveStrategy {
        <<interface>>
    }
    class RandomBot
    class ScanWinChecker
    class WinChecker {
        <<interface>>
    }
    MoveStrategy <|.. BlockingBot
    WinChecker <|.. CounterWinChecker
    MoveStrategy <|.. RandomBot
    WinChecker <|.. ScanWinChecker
    Game --> Board
    Game --> Mark
    Game --> WinChecker
    MoveStrategy --> ScanWinChecker
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**`WinChecker` has two implementations that must agree**

`ScanWinChecker` is obviously correct; `CounterWinChecker` is fast. Keeping both behind one interface makes the optimisation reviewable instead of a leap of faith.

**The board validates moves; the game owns turn order**

Two responsibilities, two objects. Fusing them is what makes this question's naive solution hard to extend to a 4×4 board.

## Run it

```bash
cd case-studies/tic-tac-toe
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Tic-Tac-Toe | N x N board, win length = N | deterministic (fixed seeds)

== 1. a 3x3 game X wins - the counters as they update ==
  X (0,0)  row0=1 col0=1 diag=1 anti=0
  O (0,1)  row0=1 col1=1 diag=0 anti=0
  X (1,1)  row1=1 col1=1 diag=2 anti=1
  O (0,2)  row0=2 col2=1 diag=0 anti=1
  X (2,2)  row2=1 col2=1 diag=3 anti=1   -> X WINS
    X O O
    . X .
    . . X
  winner = X   board cells read by the checker : 0

== 2. the same five moves, checked the naive way ==
  X (0,0)    scan re-read 11 board cells
  O (0,1)    scan re-read 9 board cells
  X (1,1)    scan re-read 12 board cells
  O (0,2)    scan re-read 11 board cells
  X (2,2)    scan re-read 11 board cells   -> X WINS
  same winner : X   total board cells read : 54   (counters: 0)
  filling an N x N board, one check after every placement:
    3x3    9 moves     scan: 107 cell reads      counters: 0 cell reads, 36 counter bumps
    5x5    25 moves    scan: 459 cell reads      counters: 0 cell reads, 100 counter bumps
    10x10  100 moves   scan: 3458 cell reads     counters: 0 cell reads, 400 counter bumps
    20x20  400 moves   scan: 26818 cell reads    counters: 0 cell reads, 1600 counter bumps

== 3. a draw ==
    X O X
    X O O
    O X X
  cells filled = 9   winner = null   last move status = DRAW

== 4. moves the board refuses ==
  X (1,1)  row1=1 col1=1 diag=1 anti=1
  REJECTED (1,1) : OCCUPIED (already holds X)
  REJECTED (3,0) : OUT_OF_BOUNDS (board is 3x3)
  REJECTED (-1,2) : OUT_OF_BOUNDS (board is 3x3)
  REJECTED (0,0) : NOT_YOUR_TURN (it is O's turn)
  it is still O's turn, and 1 cell(s) are filled - a rejected move changes nothing

== 5. exactly the same classes, 4x4, win length 4 ==
  X (0,0)  row0=1 col0=1 diag=1 anti=0
  O (0,1)  row0=1 col1=1 diag=0 anti=0
  X (1,1)  row1=1 col1=1 diag=2 anti=0
  O (0,2)  row0=2 col2=1 diag=0 anti=0
  X (2,2)  row2=1 col2=1 diag=3 anti=0
  O (0,3)  row0=3 col3=1 diag=0 anti=1
  X (3,3)  row3=1 col3=1 diag=4 anti=0   -> X WINS
    X O O O
    . X . .
    . . X .
    . . . X
  winner = X   board cells read by the checker : 0

== 6. two strategies behind one interface ==
  X = RandomBot(seed=42)
  O = BlockingBot(seed=42)
    RandomBot(seed=42)    X (2,2)  row2=1 col2=1 diag=1 anti=0    
    BlockingBot(seed=42)  O (1,2)  row1=1 col2=1 diag=0 anti=0      [random]
    RandomBot(seed=42)    X (2,0)  row2=2 col0=1 diag=1 anti=1    
...
[21 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
