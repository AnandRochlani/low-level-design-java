# Logging Framework

> Chain of responsibility for levels, appenders for destinations, and no allocation when a level is off.

**Difficulty** ★★★ · **13 files** · **14 types** · compiles and runs on JDK 25 · **Patterns:** Chain of Responsibility, Decorator, Singleton

## The problem

Design a logging library: levels, multiple destinations, formatting, and an async path — without paying for a log statement that is filtered out.

## What this implementation covers

- Level filtering with per-logger thresholds
- Multiple appenders receiving one event (console, file, async)
- Pluggable formatting
- Singleton configuration with explicit lifecycle
- Proof that a filtered-out debug call allocates nothing

## Deliberately out of scope

- Log rotation and retention
- Structured/JSON sinks and remote shipping

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Appender {
        <<interface>>
    }
    class AsyncAppender
    class ConsoleAppender
    class FileAppender
    class Holder
    class LevelHandler
    class LogEvent {
        <<record>>
    }
    class LogFormatter {
        <<interface>>
    }
    class LogHandler
    class LogLevel {
        <<enum>>
    }
    class Logger
    class LoggerConfig
    class NaiveLevelHandler
    class Overflow {
        <<enum>>
    }
    LogHandler <|-- LevelHandler
    Appender <|.. AsyncAppender
    Appender <|.. ConsoleAppender
    Appender <|.. FileAppender
    AsyncAppender --> LogEvent
    AsyncAppender --> Overflow
    FileAppender --> LogFormatter
    LevelHandler --> Appender
    LevelHandler --> LogLevel
    NaiveLevelHandler --> Appender
    NaiveLevelHandler --> LogLevel
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Level check happens before the `LogEvent` is built**

The demo prints that the filtered debug call allocated no event. This is the actual reason real logging APIs take a lambda or check `isDebugEnabled()` first.

**Appenders are a list, not an inheritance chain**

One event fans out to many destinations. `AsyncAppender` wraps another appender rather than reimplementing it.

**Configuration is a singleton with a visible seam**

Because it genuinely is process-global — and the demo shows how to keep that testable instead of a static field you can never reset.

## Run it

```bash
cd case-studies/logging-framework
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
MiniLog | config=singleton | clock=stepping (1s per event)
== 1. level filtering: rootLevel=INFO ==
    2026-08-03T09:00:00Z INFO  [main] com.shop.Checkout - order 8812 placed
    2026-08-03T09:00:01Z WARN  [main] com.shop.Checkout - payment retried once
    2026-08-03T09:00:02Z ERROR [main] com.shop.Checkout - inventory service timed out
    (the debug call printed nothing and allocated no LogEvent)
== 2. two appenders, one event ==
    2026-08-03T09:00:03Z WARN  [main] com.shop.Checkout - stock low for SKU-4471
  out-main.log now contains:
    | {"ts":"2026-08-03T09:00:03Z","level":"WARN","thread":"main","logger":"com.shop.Checkout","msg":"stock low for SKU-4471"}
== 3. same call site, different formatter ==
    {"ts":"2026-08-03T09:00:04Z","level":"INFO","thread":"main","logger":"com.shop.Checkout","msg":"order 8813 placed"}
    2026-08-03T09:00:05Z INFO  [main] com.shop.Checkout - order 8814 placed
    (Logger.java, LevelHandler.java and ConsoleAppender.java all unchanged)
== 4. WRONG TURN: a handler per level, first match wins ==
  chain: ERROR -> WARN -> INFO   (audit file hangs off INFO)
    2026-08-03T09:00:06Z INFO  [main] com.shop.Checkout - order 8815 placed
    2026-08-03T09:00:07Z ERROR [main] com.shop.Checkout - payment gateway 500
  out-naive.log contains:
    | 2026-08-03T09:00:06Z INFO  [main] com.shop.Checkout - order 8815 placed
    the ERROR printed to the console and is NOT in the audit file
    the DEBUG matched nobody and vanished with no trace at all
== 5. FIXED: a handler per destination, everybody forwards ==
  chain: console(>=DEBUG) -> audit(>=INFO)
    2026-08-03T09:00:09Z INFO  [main] com.shop.Checkout - order 8815 placed
    2026-08-03T09:00:10Z ERROR [main] com.shop.Checkout - payment gateway 500
    2026-08-03T09:00:11Z DEBUG [main] com.shop.Checkout - cart hash recomputed
  out-fixed.log contains:
    | 2026-08-03T09:00:09Z INFO  [main] com.shop.Checkout - order 8815 placed
    | 2026-08-03T09:00:10Z ERROR [main] com.shop.Checkout - payment gateway 500
    ERROR is in the file, DEBUG stayed on the console, nothing vanished
== 6. async appender: drains on shutdown ==
  accepted=5 dropped=0
  after close(): queued=0
    | 2026-08-03T09:00:12Z INFO  [main] com.shop.Checkout - async line 1
    | 2026-08-03T09:00:13Z INFO  [main] com.shop.Checkout - async line 2
    | 2026-08-03T09:00:14Z INFO  [main] com.shop.Checkout - async line 3
    | 2026-08-03T09:00:15Z INFO  [main] com.shop.Checkout - async line 4
    | 2026-08-03T09:00:16Z INFO  [main] com.shop.Checkout - async line 5
== 7. bounded queue is full: DROP vs BLOCK ==
  DROP   capacity=4 offered=10 accepted=4 dropped=6  (caller never waited)
  out-drop.log kept 4 of 10 lines
  BLOCK  capacity=4 offered=10 accepted=4 dropped=0  producer still stuck? true
  after drain: accepted=10 dropped=0
  out-block.log kept 10 of 10 lines
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
