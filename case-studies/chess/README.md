# Chess

> The if-else pyramid and the polymorphic version, running side by side and disagreeing.

**Difficulty** ★★★ · **21 files** · **20 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design a chess game: board, pieces, legal move validation, turn order and game termination. The design pressure is entirely in move validation, which is where the naive solution collapses into a type switch.

## What this implementation covers

- All six piece types with their real movement rules
- Blocking, captures and path checks
- A naive `instanceof` validator kept alongside the polymorphic one, printing where they differ
- A new piece (`Chancellor`) added without editing any existing piece
- Move history and a scripted game driver

## Deliberately out of scope

- Castling, en passant and promotion
- Check/checkmate detection and a real engine
- Clocks beyond a scripted stub

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Bishop
    class Board
    class Chancellor
    class Clock {
        <<interface>>
    }
    class Color {
        <<enum>>
    }
    class Game
    class GreedyEngine
    class King
    class Knight
    class Move
    class MoveHistory
    class MoveSource {
        <<interface>>
    }
    class NaiveMoveValidator
    class Pawn
    class Piece
    class Position
    class Queen
    class Rook
    class ScriptedClock
    class ScriptedPlayer
    Piece <|-- Bishop
    Piece <|-- Chancellor
    Piece <|-- King
    Piece <|-- Knight
    Piece <|-- Pawn
    Piece <|-- Queen
    Piece <|-- Rook
    MoveSource <|.. GreedyEngine
    Clock <|.. ScriptedClock
    MoveSource <|.. ScriptedPlayer
    Game --> Board
    Game --> Clock
    Game --> Color
    Game --> MoveHistory
    Game --> MoveSource
    Move --> Piece
    Move --> Position
    MoveHistory --> Move
    Piece --> Color
    Piece --> Position
    ScriptedClock --> Color
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Each piece owns its own movement rule**

`Piece.legalMoves(board)` is overridden per piece. The alternative — one validator that switches on piece type — is written out in `NaiveMoveValidator` and the demo prints the cases where it is simply wrong.

**`Chancellor` is the open/closed proof**

A rook+knight compound piece is added as one new file. No existing class changes. That is the demonstration the interviewer is actually looking for.

**`MoveSource` abstracts who is moving**

A scripted player and a greedy engine implement the same interface, so the game loop does not care whether a human or a bot is on the other side.

## Run it

```bash
cd case-studies/chess
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. knight: is (3,3) -> (3,6) a legal knight move? ==
       if-else pyramid : true  WRONG
       polymorphic     : false OK
  knight legal moves : 8

== 2. rook: (0,0) -> (0,5) with an ally sitting on (0,3) ==
       if-else pyramid : true  WRONG
       polymorphic     : false OK

== 3. pawn: the four special cases ==
  3a. black pawn steps forward (6,4) -> (5,4)
       if-else pyramid : false WRONG
       polymorphic     : true  OK
  3b. white pawn opening double step (1,2) -> (3,2)
       if-else pyramid : false WRONG
       polymorphic     : true  OK
  3c. white pawn captures diagonally (3,3) -> (4,4)
       if-else pyramid : false WRONG
       polymorphic     : true  OK
  3d. white pawn tries to capture STRAIGHT (3,3) -> (4,3)
       if-else pyramid : true  WRONG
       polymorphic     : false OK

== 4. new piece type: Chancellor (rook + knight) ==
  4a. rook-style slide (4,4) -> (4,7)
       if-else pyramid : false WRONG
       polymorphic     : true  OK
  4b. knight-style jump (4,4) -> (6,5)
       if-else pyramid : false WRONG
       polymorphic     : true  OK
  board.movePiece((4,4) -> (6,5)) : true   (Board.java edits needed: 0)

== 5. the honest limit: validMoves() is PSEUDO-legal ==
  white rook (1,4) -> (1,0), pinned in front of its own king
  piece.canMoveTo(...)     : true
  actually legal in chess  : false
  -> no per-piece method can see this. It is a BOARD-level rule.

== 6. undo: what a naive undo forgets ==
  start        : WHITE Knight / BLACK Pawn   black pieces = 1
  6a. naive undo -> WHITE Knight / empty   black pieces = 0  <-- the pawn is GONE
  6b. move.getCaptured() = BLACK Pawn
      Move.undo()  -> WHITE Knight / BLACK Pawn   black pieces = 1  OK
  6c. promotion (6,0)->(7,0) : WHITE Queen   notation = a8=Q
      after undo             : WHITE Pawn / empty

== 7. one List<Move>, four features ==
  1. undo depth available : 12
  2. notation             : 1. Nc3 Nf6 2. Nb1 Ng8 3. Nc3 Nf6 4. Nb1 Ng8 5. Nc3 Nf6 6. Nb1 Ng8
  3. most-repeated position occurred : 3x  -> threefold repetition, draw claimable
  4. replay: undo everything, same position as the start? true

== 8. the clock is an interface Game consults ==
  turn 1 : WHITE  Ra2    [W 2600ms / B 3000ms]
  turn 2 : BLACK  Nf6    [W 2600ms / B 1400ms]
  turn 3 : WHITE  Ra1    [W 2200ms / B 1400ms]
  turn 4 : BLACK  Ne4    [W 2200ms / B -200ms]
  result : BLACK loses on time
  Thread.sleep calls in this test : 0   (scripted clock, instant)

...
[10 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
