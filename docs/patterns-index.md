# Where each pattern actually appears

A pattern is listed here only where it is load-bearing — where removing it would force the code back into a branch on type. Patterns named but not used are worse than no patterns at all, in this repository and in an interview.

If you are revising, read the **Strategy** and **State** rows first. Between them they cover most of what an LLD interview will ask you to reach for.

## Strategy

The workhorse. One decision that varies, lifted behind an interface so the caller never branches on it.

- [Blackjack](../case-studies/blackjack/)
- [Car Rental](../case-studies/car-rental/)
- [Chess](../case-studies/chess/)
- [Elevator System](../case-studies/elevator/)
- [Food Delivery (Swiggy / Zomato)](../case-studies/food-delivery/)
- [Key-Value Store with Eviction](../case-studies/kv-store/)
- [Parking Lot](../case-studies/parking-lot/)
- [Rate Limiter](../case-studies/rate-limiter/)
- [Restaurant Management](../case-studies/restaurant/)
- [Ride Sharing (Uber / Ola)](../case-studies/ride-sharing/)
- [Snake and Ladder](../case-studies/snake-ladder/)
- [Splitwise](../case-studies/splitwise/)
- [Tic Tac Toe](../case-studies/tic-tac-toe/)

## State

When an object's legal operations change with its own state, and a pile of booleans stops being able to express it.

- [ATM](../case-studies/atm/)
- [Amazon-style Shopping](../case-studies/amazon-shopping/)
- [Food Delivery (Swiggy / Zomato)](../case-studies/food-delivery/)
- [Movie Ticket Booking](../case-studies/movie-booking/)
- [Restaurant Management](../case-studies/restaurant/)
- [Ride Sharing (Uber / Ola)](../case-studies/ride-sharing/)
- [Vending Machine](../case-studies/vending-machine/)

## Decorator

Add behaviour by wrapping, so the wrapped class stays simple and callers opt in to the cost.

- [Car Rental](../case-studies/car-rental/)
- [Key-Value Store with Eviction](../case-studies/kv-store/)
- [Logging Framework](../case-studies/logging-framework/)

## Value Object

Not a GoF pattern, but the one that prevents the most bugs here: small immutable types with real equality, so money and date ranges cannot go wrong.

- [Hotel Management](../case-studies/hotel-management/)
- [Immutability & Defensive Copies](../concepts/immutability/)
- [Meeting Scheduler](../case-studies/meeting-scheduler/)

## Observer

One thing happens; several unrelated things need to react — without the publisher knowing any of them exist.

- [Restaurant Management](../case-studies/restaurant/)
- [Stack Overflow](../case-studies/stack-overflow/)

## Singleton

Genuinely process-global state — and how to keep it testable anyway.

- [Creational Pattern Selector](../concepts/creational-selector/)
- [Logging Framework](../case-studies/logging-framework/)

## Abstract Factory

- [Creational Pattern Selector](../concepts/creational-selector/)

## Bridge

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Builder

- [Creational Pattern Selector](../concepts/creational-selector/)

## Chain of Responsibility

A request walks a chain until something deals with it.

- [Logging Framework](../case-studies/logging-framework/)

## Command

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Composite

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Facade

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Factory Method

- [Creational Pattern Selector](../concepts/creational-selector/)

## Flyweight

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Iterator

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Mediator

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Memento

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Prototype

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Simple Factory

- [Creational Pattern Selector](../concepts/creational-selector/)

## Template Method

- [Pattern Catalogue](../concepts/patterns-catalog/)

## Visitor

- [Pattern Catalogue](../concepts/patterns-catalog/)

---

## Patterns with no entry above

Command, Template Method, Facade, Composite, Bridge, Flyweight, Prototype, Iterator, Mediator, Memento and Visitor live in [the pattern catalogue](../concepts/patterns-catalog/) as compact standalone demos. They come up as follow-up questions rather than as the shape of a whole design, so they are not woven into the case studies.

*All of these are taught as the fix to a problem you have actually hit in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). The distributed-systems counterpart is [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
