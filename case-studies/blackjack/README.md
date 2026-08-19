# Blackjack

> The ace problem: one hand, three totals, and why `Card.value() -> int` is wrong.

**Difficulty** ★★☆ · **11 files** · **17 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design a blackjack table: shoe, hands, dealer policy, player decisions and payouts. The modelling trap is the ace, which is worth 1 or 11 depending on the rest of the hand.

## What this implementation covers

- Hand evaluation with soft/hard totals and ace demotion
- Dealer policy as a strategy (stand on soft 17, etc.)
- Player decision-making behind an interface
- A stacked shoe so every rule scenario is reproducible
- Payouts including blackjack and push

## Deliberately out of scope

- Splitting, doubling down and insurance
- Card counting and shoe penetration

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Action {
        <<enum>>
    }
    class Card {
        <<record>>
    }
    class DealerPolicy {
        <<interface>>
    }
    class Hand
    class HitBelow
    class HitOnSoft17
    class Money
    class Outcome {
        <<enum>>
    }
    class PlayerBrain {
        <<interface>>
    }
    class Rank {
        <<enum>>
    }
    class Score {
        <<record>>
    }
    class ScriptedBrain
    class Seat
    class Shoe
    class StandOnAll17
    class Suit {
        <<enum>>
    }
    class Table
    PlayerBrain <|.. HitBelow
    DealerPolicy <|.. HitOnSoft17
    PlayerBrain <|.. ScriptedBrain
    DealerPolicy <|.. StandOnAll17
    Hand --> Card
    PlayerBrain --> Action
    Seat --> Hand
    Seat --> PlayerBrain
    Shoe --> Card
    Table --> DealerPolicy
    Table --> Seat
    Table --> Shoe
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Value belongs to the *hand*, not the card**

The demo prints what a naive `Card.value() -> int` model reports (bust) against what the hand actually holds (still playing). This single comparison is the lesson.

**`DealerPolicy` and `PlayerBrain` are separate interfaces**

House rules and player decisions change independently.

**The shoe is stacked for the demo**

Deterministic output beats a random deal you cannot reason about.

## Run it

```bash
cd case-studies/blackjack
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Blackjack | money = int paise | rule scenarios deal from a stacked shoe

== 1. the ace is not worth a number: one hand, three totals ==
  A♠        11 = 11   -> 11 (soft)
  A♠ 9♥     11 + 9 = 20   -> 20 (soft)
  A♠ 9♥ 5♦  11 + 9 + 5 = 25 > 21, demote an ace -> 15   -> 15 (hard)
  what a Card.value() -> int model reports : 25   <- BUST, and wrong
  what the hand actually reports          : 15   <- still playing
  A♣ A♥ 9♠  11 + 11 + 9 = 31 > 21, demote an ace -> 21   -> 21 (soft)   (two aces, only one can be 11)

== 2. a natural pays 3:2 ==
  house rule   : S17 (stand on all 17s)
  dealer shows : 9♣ + [face down]
  Asha    dealt : A♠ K♦  = 21 (soft)   <- BLACKJACK
  dealer turns over 7♥ : 9♣ 7♥ = 16 (hard)
  no live hands left - the dealer does not draw
  Asha    : 21 (soft) vs dealer 16 (hard) -> blackjack! pays 3:2  +Rs.150.00   bankroll Rs.1150.00

== 3. the player busts first - and that is the whole house edge ==
  house rule   : S17 (stand on all 17s)
  dealer shows : 8♥ + [face down]
  Asha    dealt : 10♠ 6♦  = 16 (hard)
  Asha    hits  : 9♣  -> 10♠ 6♦ 9♣ = 25 (hard)   <- BUST
  dealer turns over 5♣ : 8♥ 5♣ = 13 (hard)
  no live hands left - the dealer does not draw
  Asha    : 25 (hard) vs dealer 13 (hard) -> loses  -Rs.100.00   bankroll Rs.900.00

== 4. the dealer hits to policy and busts ==
  house rule   : S17 (stand on all 17s)
  dealer shows : 6♣ + [face down]
  Asha    dealt : 10♠ 9♥  = 19 (hard)
  Asha    stands: 19 (hard)
  dealer turns over 9♦ : 6♣ 9♦ = 15 (hard)
  dealer  hits  : 7♠  -> 6♣ 9♦ 7♠ = 22 (hard)   <- DEALER BUST
  Asha    : 19 (hard) vs dealer 22 (hard) -> wins  +Rs.100.00   bankroll Rs.1100.00

== 5. a push: the stake comes back, nobody wins ==
  house rule   : S17 (stand on all 17s)
  dealer shows : Q♦ + [face down]
  Asha    dealt : 10♠ 10♥  = 20 (hard)
  Asha    stands: 20 (hard)
  dealer turns over K♣ : Q♦ K♣ = 20 (hard)
  dealer  stands: 20 (hard)   (the policy said stop)
  Asha    : 20 (hard) vs dealer 20 (hard) -> push  Rs.0.00   bankroll Rs.1000.00

== 6a. SAME cards, house rule 1: dealer stands on soft 17 ==
  house rule   : S17 (stand on all 17s)
  dealer shows : A♦ + [face down]
  Asha    dealt : 10♠ 9♥  = 19 (hard)
  Asha    stands: 19 (hard)
  dealer turns over 6♠ : A♦ 6♠ = 17 (soft)
  dealer  stands: 17 (soft)   (the policy said stop)
  Asha    : 19 (hard) vs dealer 17 (soft) -> wins  +Rs.100.00   bankroll Rs.1100.00

== 6b. SAME cards, house rule 2: dealer hits soft 17 ==
  house rule   : H17 (hit on soft 17)
  dealer shows : A♦ + [face down]
  Asha    dealt : 10♠ 9♥  = 19 (hard)
  Asha    stands: 19 (hard)
  dealer turns over 6♠ : A♦ 6♠ = 17 (soft)
...
[33 more lines — run it yourself]
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
