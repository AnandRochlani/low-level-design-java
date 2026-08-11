# The 45-minute LLD interview

Most people prepare for an LLD interview by learning designs. That is the wrong unit of
preparation. You are not being tested on whether you know what a good parking lot looks
like — the interviewer already knows what it looks like. You are being tested on whether
you can produce one, out loud, with someone watching, inside forty-five minutes.

That makes it a time-management test wearing a design costume. So the first thing to fix
is not your knowledge of patterns. It is your clock.

---

## 1. The clock

Five phases, fixed budgets. The budgets matter more than the contents, because every
minute you overspend early is taken from the phase that actually differentiates senior
candidates.

| Minutes | Phase | What you are producing |
|---:|---|---|
| 0–8 | **Requirements** | Written-down answers, visible to the interviewer. No design yet. |
| 8–15 | **Entities and class diagram** | Nouns become classes. Boxes and relationships, narrated. |
| 15–25 | **Core flow and APIs** | One operation walked end to end. Method signatures before bodies. |
| 25–38 | **Code** | The classes that matter. Not all of them. Never all of them. |
| 38–45 | **Follow-ups** | Extensions, edge cases, "how would you scale this". |

Count the code phase: thirteen minutes out of forty-five.

That surprises people, because the round is usually called a coding round. But the
interviewer already knows you can write a loop. What they do not know is whether you can
take a vague sentence from a stakeholder and turn it into a structure that survives the
next six months of feature requests. **The code exists to prove the design. It is
evidence, not the argument.**

The two ways candidates lose on the clock:

- **Drawing forever.** The most beautiful class diagram in the world, and at minute
  forty-three, not one line of code. This is the most common failure.
- **Coding immediately.** Straight to `class ParkingLot` at minute two, and by minute
  twenty they are rewriting it because they never asked whether reservations were in scope.

Eight minutes of requirements feels enormous while you are sitting there. It is not.
Every minute skipped at the front costs about three at the back.

---

## 2. The six buckets

"Any questions?" is the most expensive sentence in a design interview. It is a question
about questions — it hands the interviewer the wheel and signals that you have no method.

Walk in with a checklist you run every single time. The problems change; the buckets do
not. And the interviewer is scoring this phase — not your answers, which they already
know, but **which questions you thought to ask**.

### ① Actors — who touches this?

Drivers, sure. But is there an attendant issuing tickets? An admin who configures floors
and pricing? Every actor you surface is a set of operations you would otherwise have
missed. Every actor you rule out is code you do not write.

### ② Scope — what is in, and what is out?

This is the bucket that wins interviews and the one almost everybody skips. Nearly every
candidate asks what the system does. Almost nobody asks what it *does not* do.

**Scope is the only bucket that gives you time back.** Ask four scoping questions in one
breath and you can delete more code than you will write:

> "One lot or a chain? Do I need real payments, or can payment be a black box that returns
> success? Is reservation in scope? Do I model boom gates, cameras, sensors?"

Notice the *shape* of the payment question. Do not ask "should I support payments?" —
offer a black box that returns success. Give the interviewer a cheap way to say yes and
they will take it.

### ③ Core operations — the three to five verbs

Park. Unpark. Pay. If you cannot list the verbs, you cannot design the system. State them
back as a sentence and ask "full set?" — it is a fast way to surface the one operation
they were waiting for you to miss.

### ④ Scale and limits — for structure, not performance

How many floors, how many spots, how many users. You are not asking so you can optimise.
You are asking because **one floor and ten floors are different class diagrams**. Scale
questions in an LLD round are structural questions.

### ⑤ Rules and edge cases — where the interesting classes come from

What happens when it is full? Can a motorcycle take a car spot? Can a ticket be lost?
These questions produce the classes that make a design look considered rather than
copied. This is also where you find the states that turn a boolean into a state machine.

### ⑥ Non-functional — concurrency, persistence, failure

Usually one sentence each. Asking at all is a senior signal, even when the answer is "do
not worry about it". If concurrency *is* in scope, you have just learned that the design
needs a locking story — see [Movie Ticket Booking](../case-studies/movie-booking/) for
what that looks like.

---

## 3. Running the buckets, compressed

Here is what the whole eight minutes sounds like on "design a parking lot", with the
interviewer's typical answers:

> **You:** Who touches this — drivers only, or is there an attendant and an admin who
> configures floors and prices?
> **Them:** Drivers, and a light admin.
>
> **You:** One lot or a chain? Real payments, or a black box returning success?
> Reservations in scope? Hardware — gates, cameras, sensors?
> **Them:** One lot, black box, no reservations, no hardware.
>
> **You:** So the core loop is: a vehicle arrives, we find it a spot and issue a ticket;
> later it exits, we price the stay and free the spot. Plus an admin configures floors.
> Full set?
> **Them:** That is it.
>
> **You:** Roughly how many floors and spots? Do spots have types?
> **Them:** A few floors, a few hundred spots, three sizes.
>
> **You:** What happens when it is full — refuse at the gate? Can a bike take a compact
> spot if the bike spots are gone?
> **Them:** Refuse. And yes, fall back to a larger spot.
>
> **You:** Concurrency — should I assume one gate at a time, or simultaneous entries?
> **Them:** Assume single-threaded for now.

Six buckets, under two minutes of actual speaking, and a scope small enough to finish.
Look at what left the room: a multi-lot hierarchy, a payment gateway, a reservation system
with holds and expiry, and a hardware layer.

That last exchange also just told you the design does *not* need locking — which is a
thing you now get to say out loud, and a follow-up you can offer at minute forty.

---

## 4. What the interviewer is actually scoring

In rough order of weight:

1. **Did you scope it?** Could you finish what you promised in the time you had?
2. **Do your abstractions have a reason?** Every interface should answer "what varies
   here?" An interface with one implementation and no plausible second one is decoration.
3. **Can you defend a decision you did not make?** "I used an enum rather than a class
   hierarchy for spot type because sizes are a closed set of labels with no behaviour" is
   worth more than any amount of extra code.
4. **Did you write code that runs?** Not pseudocode. Not a sketch. Compiling-shaped Java
   with real method signatures.
5. **Did you reach the follow-ups?** Only candidates who protected the clock get here.

Note what is *not* on that list: the number of design patterns you named. Naming a pattern
you did not need is actively negative — it reads as pattern-matching rather than
reasoning. Every pattern in [this repository](../README.md) is introduced as the fix to a
problem the demo shows failing first, which is the same order you should introduce one in
an interview.

---

## 5. How to practise with this repository

Reading a finished design teaches you far less than rebuilding one. For any system here:

1. Read **only** the "The problem" and "Deliberately out of scope" sections of its README.
2. Close the tab. Set a timer for ten minutes and draw your own class diagram on paper.
3. Open the README's diagram and diff it against yours. Differences are not failures —
   for each one, decide which version you would defend.
4. Read "Design decisions worth defending". That section is the interview.
5. Run the demo and read the output.

Start with [Vending Machine](../case-studies/vending-machine/) and
[Snake and Ladder](../case-studies/snake-ladder/) — both are small enough to hold in your
head. Then [Parking Lot](../case-studies/parking-lot/), which is the one you are most
likely to actually be asked.

---

*This is the short written form of the interview framework taught in
[Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9),
where each phase is worked through on camera against a running clock.*
