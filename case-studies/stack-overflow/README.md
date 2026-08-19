# Stack Overflow

> An event bus where reputation and badges are listeners, not `if` statements in the vote handler.

**Difficulty** ★★☆ · **10 files** · **20 types** · compiles and runs on JDK 25 · **Patterns:** Observer

## The problem

Design a Q&A site: questions, answers, votes, comments, tags, reputation and badges. The trap is putting reputation arithmetic inside the vote method.

## What this implementation covers

- Questions and answers sharing common `Post` machinery
- Voting with reputation effects
- Accepting an answer
- Reputation and badge engines as independent event listeners
- Tag-based search

## Deliberately out of scope

- Moderation, flags and privileges
- Full-text search ranking

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Answer
    class AnswerAccepted {
        <<record>>
    }
    class AnswerPosted {
        <<record>>
    }
    class Badge {
        <<enum>>
    }
    class BadgeEngine
    class Comment {
        <<record>>
    }
    class CommentAdded {
        <<record>>
    }
    class DomainEvent {
        <<interface>>
    }
    class EventBus
    class Listener {
        <<interface>>
    }
    class Post
    class PostVoted {
        <<record>>
    }
    class Question
    class QuestionPosted {
        <<record>>
    }
    class ReputationEngine
    class Rule {
        <<enum>>
    }
    class StackOverflow
    class Status {
        <<enum>>
    }
    class User
    class VoteType {
        <<enum>>
    }
    Post <|-- Answer
    Post <|-- Question
    DomainEvent <|.. AnswerAccepted
    DomainEvent <|.. AnswerPosted
    DomainEvent <|.. CommentAdded
    DomainEvent <|.. PostVoted
    DomainEvent <|.. QuestionPosted
    Answer --> Question
    EventBus --> Listener
    Post --> Comment
    Post --> User
    Post --> VoteType
    Question --> Answer
    Question --> Status
    ReputationEngine --> Rule
    StackOverflow --> EventBus
    StackOverflow --> Question
    User --> Badge
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Reputation and badges subscribe to a `DomainEvent`**

The vote path publishes 'question upvoted' and returns. Adding a badge rule never touches voting code. This is Observer earning its place rather than being name-dropped.

**`Question` and `Answer` extend a shared `Post`**

Votes, scores and authorship are identical; only acceptance differs. The inheritance is justified by shared behaviour, not by taxonomy.

**The event bus is synchronous and in-process**

Stated plainly rather than pretending to be Kafka — and it is the natural place to discuss what changes if it were not.

## Run it

```bash
cd case-studies/stack-overflow
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
Q&A site | listeners: ReputationEngine, BadgeEngine | everyone starts at 1 rep
== 1. a question is posted ==
  Q-1  Kabir asks: "Why does my generic method not compile?"  tags=[java, generics]
== 2. two answers, same Post machinery ==
  A-1  Meera answers Q-1: "You need a bounded wildcard: List<? extends Number>."
  A-2  Arjun answers Q-1: "Just cast it to Object and move on."
== 3. the question is upvoted (+5 to the asker) ==
  ^  Rhea upvotes Q-1  (question by Kabir, score now 1)
     [rep]   Kabir   1 -> 6   +5 QUESTION_UPVOTED
== 4. an answer is upvoted (+10, a different rule, same event) ==
  ^  Rhea upvotes A-1  (answer by Meera, score now 1)
     [rep]   Meera   1 -> 11   +10 ANSWER_UPVOTED
== 5. the other answer banks some reputation too ==
  ^  Meera upvotes A-2  (answer by Arjun, score now 1)
     [rep]   Arjun   1 -> 11   +10 ANSWER_UPVOTED
== 6. second upvote takes A-1 to score 2 - a badge fires by itself ==
  ^  Kabir upvotes A-1  (answer by Meera, score now 2)
     [rep]   Meera   11 -> 21   +10 ANSWER_UPVOTED
     [badge] Meera earns "Good Answer" - an answer reached a score of 2
== 7. a downvote costs the author 2 and the voter 1 (Rhea floors at 1) ==
  v  Rhea downvotes A-2  (answer by Arjun, score now 0)
     [rep]   Arjun   11 -> 9   -2 POST_DOWNVOTED
     [rep]   Rhea    1 -> 1   -1 DOWNVOTE_CAST  (floored at 1)
== 8. rejected: you cannot vote on your own post ==
  x  Meera cannot vote on their own answer A-1
== 9. rejected: you cannot vote twice ==
  x  Rhea has already voted on A-1
== 10. the asker accepts an answer (+15, two more badges) ==
  *  Kabir accepts A-1 on Q-1
     [rep]   Meera   21 -> 36   +15 ANSWER_ACCEPTED
     [badge] Meera earns "First Accept" - your answer was accepted
     [badge] Kabir earns "Curator" - you accepted an answer on your own question
== 11. rejected: only the asker accepts, and only once ==
  x  only Kabir may accept an answer on Q-1
  x  Q-1 already accepted A-1
== 12. a comment thread hangs off the same Post ==
  -  C-1 on A-1  Arjun: "This fixed it for me too."
  -  C-2 on A-1  Kabir: "Worked - thanks. Adding the wildcard was the whole bug."
  A-1 now has 2 comments and score 2; A-1 accepted? true
== 13. a NEW listener, added at runtime, zero edits anywhere else ==
  ^  Kabir upvotes A-2  (answer by Arjun, score now 1)
     [rep]   Arjun   9 -> 19   +10 ANSWER_UPVOTED
     [notify] Arjun: your answer A-2 was upvoted by Kabir
== 14. tag index (search is out of scope - this is a map) ==
  tag "generics" -> [Q-1 (question by Kabir, score 1)]
  tag "kotlin"   -> []
== 15. reputation board ==
  rep   user      badges
  36    Meera     [Good Answer, First Accept]
  19    Arjun     -
  6     Kabir     [Curator]
  1     Rhea      -
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
