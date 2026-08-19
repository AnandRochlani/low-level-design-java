# Rate Limiter

> Four algorithms, one interface, and a broken token bucket kept in for contrast.

**Difficulty** ★★★ · **9 files** · **11 types** · compiles and runs on JDK 25 · **Patterns:** Strategy

## The problem

Design a rate limiter that allows N requests per window. The design question is which algorithm, and the engineering question is how to test any of them without sleeping.

## What this implementation covers

- Token bucket, fixed window, sliding window log, sliding window counter
- A deliberately unsafe token bucket to show the race it loses
- A manual `Ticker` so every result is deterministic
- The burst behaviour of each algorithm printed as a visible pattern

## Deliberately out of scope

- Distributed counters and cross-node coordination
- Per-tenant configuration storage

*Naming what you cut, and why, is worth more in an interview than quietly implementing more.*

## Class diagram

```mermaid
classDiagram
    direction LR
    class Bucket
    class Counter
    class FixedWindowLimiter
    class ManualTicker
    class RateLimiter {
        <<interface>>
    }
    class SlidingWindowCounterLimiter
    class SlidingWindowLogLimiter
    class Ticker {
        <<interface>>
    }
    class TokenBucketLimiter
    class UnsafeTokenBucket
    class Windows
    RateLimiter <|.. FixedWindowLimiter
    Ticker <|.. ManualTicker
    RateLimiter <|.. SlidingWindowCounterLimiter
    RateLimiter <|.. SlidingWindowLogLimiter
    RateLimiter <|.. TokenBucketLimiter
    RateLimiter <|.. UnsafeTokenBucket
    FixedWindowLimiter --> Counter
    FixedWindowLimiter --> Ticker
    SlidingWindowCounterLimiter --> Ticker
    SlidingWindowCounterLimiter --> Windows
    SlidingWindowLogLimiter --> Ticker
    TokenBucketLimiter --> Bucket
    TokenBucketLimiter --> Ticker
    UnsafeTokenBucket --> Bucket
    UnsafeTokenBucket --> Ticker
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**Time is injected via `Ticker`**

Every one of these algorithms is a function of time. Injecting the clock is what makes the tests deterministic instead of flaky — and it is the single best thing to point at when the interviewer asks how you would test it.

**`UnsafeTokenBucket` ships alongside the safe one**

The demo runs both under contention and prints the over-admission. Showing the failure is more convincing than asserting the fix.

**All four implement one `RateLimiter` interface**

Which makes the trade-off table concrete: same call site, four different burst profiles.

## Run it

```bash
cd case-studies/rate-limiter
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
== 1. token bucket: capacity 5, refill 1 token/sec ==
  t=0.000s  8 requests, all in the same instant
  [+++++xxx]  5/8 allowed   tokens left 0.0
  -> a full bucket is a licence to burst. That is the feature, not a bug.

== 2. same bucket, three seconds later ==
  t=3.000s  tokens refilled to 3.0, fire 5
  [+++xx]  3/5 allowed   tokens left 0.0
  t=4.500s  1.5s later -> 1.5 tokens (a partial token is still not a request)
  [+xx]  1/3 allowed   tokens left 0.5

== 3. the boundary burst: 5 requests per 60s, fired at t=55s and t=61s ==
  t=55.000s   (window 0)
    fixed-window      [+++++]  5/5 allowed
    sliding-log       [+++++]  5/5 allowed
    sliding-counter   [+++++]  5/5 allowed
  t=61.000s   (window 1 -- six seconds later)
    fixed-window      [+++++]  5/5 allowed   <-- 10 requests in 6 seconds, limit was 5 per 60
    sliding-log       [xxxxx]  0/5 allowed   5 timestamps still in the window
    sliding-counter   [+xxxx]  1/5 allowed   estimate now 5.92

== 4. the sliding counter's arithmetic, at t=61s ==
    previous window count = 5, elapsed into window 1 = 1s of 60 = 1.67%
    estimate = 5 * (1 - 0.0167) + 0 = 4.92  ->  4.92 < 5, so ONE gets in
    then     = 5 * (1 - 0.0167) + 1 = 5.92  ->  the rest are refused
    exact would say 5. It says 4.92. That 0.08 is the price of two ints.

== 5. one limiter, independent clients ==
  key-C  [+++xx]  3/5 allowed   tokens left 0.0
  key-D  [+++xx]  3/5 allowed   tokens left 0.0
  -> key-C exhausting itself does not cost key-D a single token.

== 6. 200 threads x 20 requests = 4000 attempts, bucket holds 100 ==
     (clock frozen, so the correct answer is EXACTLY 100)
  token-bucket (UNSYNCHRONISED)     allowed 735   over by 635   tokens left 0.0
  token-bucket                      allowed 100   over by 0   tokens left 0.0

  the unsafe number changes every run. that is the whole problem with it.
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
