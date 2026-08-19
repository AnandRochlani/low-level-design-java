# Pattern Catalogue

> The remaining GoF patterns as compact, runnable demos.

**Difficulty** ★★☆ · **5 files** · **41 types** · compiles and runs on JDK 25 · **Patterns:** Command, Template Method, Facade, Composite, Bridge, Flyweight, Prototype, Iterator, Mediator, Memento, Visitor

## The problem

Command, Template Method, Facade, Composite, Bridge, Flyweight, Prototype, Iterator, Mediator, Memento and Visitor — the patterns that come up in follow-up questions rather than as the main design.

## What this implementation covers

- Command and Template Method
- Facade and Composite
- Bridge, Flyweight and Prototype
- Iterator, Mediator, Memento and Visitor

## Class diagram

```mermaid
classDiagram
    direction LR
    class AreaVisitor
    class BoardLayout
    class BoardSnapshot {
        <<record>>
    }
    class CardPayment
    class ChatMediator {
        <<interface>>
    }
    class ChatRoom
    class ChessBoard
    class CircleShape {
        <<record>>
    }
    class CoffeeMode
    class CommandHistory
    class CsvExporter
    class Document
    class EditorCommand {
        <<interface>>
    }
    class FileNode
    class FolderNode
    class Glyph
    class GlyphFactory
    class InventoryService
    class JsonExporter
    class L186Demo
    class L48Demo
    class L49Demo
    class L50Demo
    class L51Demo
    class MachineMode
    class Member
    class MoveHistory
    class Node {
        <<interface>>
    }
    class OrderFacade
    class PaymentMode {
        <<interface>>
    }
    class PaymentService
    class Playlist
    class ReportExporter
    class SeatBookingService
    class ShapeVisitor {
        <<interface>>
    }
    class ShippingService
    class SnackMode
    class SquareShape {
        <<record>>
    }
    class TypeCommand
    class UpiPayment
    class VisitableShape {
        <<interface>>
    }
    MachineMode <|-- CoffeeMode
    ReportExporter <|-- CsvExporter
    ReportExporter <|-- JsonExporter
    MachineMode <|-- SnackMode
    ShapeVisitor <|.. AreaVisitor
    PaymentMode <|.. CardPayment
    ChatMediator <|.. ChatRoom
    VisitableShape <|.. CircleShape
    Node <|.. FileNode
    Node <|.. FolderNode
    VisitableShape <|.. SquareShape
    EditorCommand <|.. TypeCommand
    PaymentMode <|.. UpiPayment
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Each file is independently runnable**

These are reference demos to reread before an interview, not a framework.

## Run it

Each file in this folder has its own `main`. For example:

```bash
cd concepts/patterns-catalog
javac -d out *.java
java -cp out L186Demo
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
$ java L186Demo      # L186_FollowUpAnswers.java
first  : BK-A14-asha
retry  : BK-A14-asha
second : rejected — seat A14 already held by asha

$ java L48Demo      # L48_CommandTemplate.java
after typing : Hello world
after undo   : Hello
csv          : name,amount
rent,5000
json         : {"rows":["rent 5000"]}

$ java L49Demo      # L49_FacadeComposite.java
  [inventory] reserved 2 x KBD-1
  [payment]   charged 99800 paise to **** 4242
  [shipping]  scheduled KBD-1 -> Pune
order: PAY-1001 / SHIP-77
tree size: 46 KB

$ java L50Demo      # L50_BridgeFlyweightPrototype.java
  [upi]  collected 2000 paise
  dropping a snack
  [card] collected 3500 paise
  brewing a coffee
  'a' [Menlo] at 0,0
  'a' [Menlo] at 10,0
  'a' [Menlo] at 20,0
  glyph objects created: 1
shallow -> original now: [Ke1, Qd1, Ra1]
deep    -> original now: [Ke1, Qd1, Ra1]

$ java L51Demo      # L51_IteratorMediatorMementoVisitor.java
  playing Kesariya
  playing Tum Hi Ho
  playing Channa Mereya
  Ravi <- Asha: standup in 5
after move: start e4
after undo: start
total area: 7.14
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
