#!/usr/bin/env python3
"""
Regenerate every README in this repository from the Java sources.

Nothing in the generated docs is hand-typed prose about *code shape*: the class
diagrams are parsed out of the .java files and the terminal output is captured by
actually compiling and running each demo on the JDK in JAVA_HOME. Only the
narrative fields in CATALOG below are authored by a human.

    python3 tools/generate_docs.py            # regenerate everything
    python3 tools/generate_docs.py --no-run   # skip compile+run (fast, keeps old output)

Requires a JDK. Verified on 25.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA_HOME = os.environ.get("JAVA_HOME", "/opt/homebrew/opt/openjdk")
JAVAC = Path(JAVA_HOME) / "bin" / "javac"
JAVA = Path(JAVA_HOME) / "bin" / "java"

COURSE_URL = (
    "https://www.udemy.com/course/low-level-design-java-lld-interview/"
    "?referralCode=94FF32AECCB2C9E278E9"
)
COURSE_NAME = "Low-Level Design in Java: OOP, SOLID & 11 Design Patterns"

HLD_COURSE_URL = (
    "https://www.udemy.com/course/system-design-fundamental/"
    "?referralCode=4D123B9F202E6D906A73"
)
HLD_COURSE_NAME = "System Design Fundamentals for Interviews"

SITE_URL = "https://anandrochlani.com"

# Classes that are demo drivers, not part of the design under discussion.
DRIVER_TYPES = {"Main", "DrillDemo"}

# --------------------------------------------------------------------------
# Authored narrative. Everything else on the page is derived from the code.
# --------------------------------------------------------------------------

CATALOG: dict[str, dict] = {
    # ---------------- case studies ----------------
    "parking-lot": dict(
        title="Parking Lot",
        stars=2,
        tagline="The classic opener. Two strategies swapped at runtime, and a lot that can actually fill up.",
        problem=(
            "Design a parking lot that issues a ticket when a vehicle arrives, finds it a spot that "
            "actually fits, prices the stay on exit, and frees the spot. The interview question has no "
            "natural edge — every feature is plausibly in scope — so the design work is mostly deciding "
            "what to leave out."
        ),
        scope=[
            "Multiple floors, each with typed spots (motorcycle / compact / large)",
            "Spot allocation by size with fallback to a larger spot when the exact size is full",
            "Ticketing on entry, priced receipt on exit, spot released back to the floor",
            "Pricing and allocation both swappable while the lot is running",
            "A genuinely full lot: entry is refused rather than silently mis-parked",
        ],
        out_of_scope=[
            "Payment gateways — payment is a black box that returns success",
            "Reservations and holds (that is a scheduling problem, not a parking one)",
            "Multi-lot hierarchies, boom gates, cameras, sensors",
        ],
        decisions=[
            ("Pricing is a `PricingStrategy`, not an `if` on a rate type",
             "`HourlyPricing` and `FlatPricing` are interchangeable at runtime — the demo swaps them "
             "mid-run and the lot does not notice. Adding weekend pricing is a new class, not an edit "
             "to `ParkingLot`."),
            ("Allocation is a separate strategy from pricing",
             "`SpotAllocationStrategy` answers *where*, `PricingStrategy` answers *how much*. Fusing "
             "them is the most common mistake in this question — they change for different reasons."),
            ("`Vehicle` is a small hierarchy, `SpotType` is an enum",
             "Vehicles differ in behaviour (what fits them); spot sizes are a closed set of labels. "
             "Making both class hierarchies doubles the code and buys nothing."),
            ("Entry returns `Optional<Ticket>`",
             "A full lot is a normal outcome, not an exception. The caller is forced to handle it."),
        ],
    ),
    "elevator": dict(
        title="Elevator System",
        stars=2,
        tagline="Two schedulers over the same car, printed side by side so you can see FCFS lose.",
        problem=(
            "Design an elevator that takes hall calls (floor + direction) and car buttons, and decides "
            "where to go next. The whole question lives in the scheduling policy, so the design has to "
            "make that policy replaceable and observable."
        ),
        scope=[
            "Hall calls with a direction, plus in-car destination buttons",
            "Two scheduling strategies — FCFS and LOOK — over the identical request stream",
            "A time-stepped simulation that prints the car's position each tick",
            "Requests arriving while the car is already moving",
        ],
        out_of_scope=[
            "Multiple cars and bank-level dispatch",
            "Door timing, weight limits, maintenance mode",
        ],
        decisions=[
            ("`SchedulingStrategy` is the only thing that changes between the two runs",
             "The car, the building and the request stream are identical — so the printed difference "
             "is attributable entirely to the policy. That is what makes the demo an argument."),
            ("Requests are values, not callbacks",
             "A `Request` carries floor and direction. Keeping it dumb lets the strategy re-sort the "
             "pending set freely without side effects."),
            ("Simulation time is stepped explicitly",
             "No sleeping, no wall clock — the run is deterministic and diffable."),
        ],
    ),
    "movie-booking": dict(
        title="Movie Ticket Booking",
        stars=3,
        tagline="The concurrency one. 50 threads race for seat A5; exactly one wins.",
        problem=(
            "Design seat booking for a cinema show. The interesting requirement is not the catalogue — "
            "it is that two users must never both get seat A5, and a hold must expire if the user walks "
            "away mid-payment."
        ),
        scope=[
            "Seat holds with an expiry, then confirmation on payment",
            "A real 50-thread race for a single seat, with the winner asserted",
            "Losers being refused at payment time, not silently overwritten",
            "Seat types and per-type pricing",
        ],
        out_of_scope=[
            "Real payment processing",
            "Multi-screen scheduling and showtime management",
            "Distributed locking across servers — the lock here is in-process on purpose",
        ],
        decisions=[
            ("`SeatLockProvider` is an interface with the locking semantics stated on it",
             "It is the seam where an in-memory lock would be swapped for Redis. Naming it explicitly "
             "is what lets you answer 'how does this work across two servers?' without redesigning."),
            ("The hold is a first-class object with an owner and a deadline",
             "A boolean `isBooked` cannot express 'held by someone else until 10:04:30', which is the "
             "state the whole question turns on."),
            ("The race is in the test, not in prose",
             "The demo actually spawns the threads and prints how many holds were granted. Claiming "
             "thread-safety and demonstrating it are different things."),
        ],
    ),
    "splitwise": dict(
        title="Splitwise",
        stars=2,
        tagline="Three split strategies and a settlement pass that minimises transfers.",
        problem=(
            "Design expense sharing for a group: someone pays, the cost is split by some rule, and at "
            "the end everyone should settle up in as few transfers as possible."
        ),
        scope=[
            "Equal, exact-amount and percentage splits",
            "A running balance sheet across many expenses",
            "Settlement that reduces the debt graph to a small set of transfers",
            "Money as integer minor units, never floating point",
        ],
        out_of_scope=[
            "Currencies and FX",
            "Payment rails — settlement produces instructions, not transfers",
        ],
        decisions=[
            ("`SplitStrategy` returns shares; it never touches balances",
             "Splitting and bookkeeping are separate responsibilities. A new split rule cannot corrupt "
             "the ledger because it has no access to it."),
            ("Exact and percentage splits validate that they sum to the total",
             "Rounding is where these implementations quietly go wrong; the remainder is assigned "
             "deterministically rather than dropped."),
            ("Money is an integer paise/cent value object",
             "`double` for money is the fastest way to fail this interview."),
        ],
    ),
    "rate-limiter": dict(
        title="Rate Limiter",
        stars=3,
        tagline="Four algorithms, one interface, and a broken token bucket kept in for contrast.",
        problem=(
            "Design a rate limiter that allows N requests per window. The design question is which "
            "algorithm, and the engineering question is how to test any of them without sleeping."
        ),
        scope=[
            "Token bucket, fixed window, sliding window log, sliding window counter",
            "A deliberately unsafe token bucket to show the race it loses",
            "A manual `Ticker` so every result is deterministic",
            "The burst behaviour of each algorithm printed as a visible pattern",
        ],
        out_of_scope=[
            "Distributed counters and cross-node coordination",
            "Per-tenant configuration storage",
        ],
        decisions=[
            ("Time is injected via `Ticker`",
             "Every one of these algorithms is a function of time. Injecting the clock is what makes "
             "the tests deterministic instead of flaky — and it is the single best thing to point at "
             "when the interviewer asks how you would test it."),
            ("`UnsafeTokenBucket` ships alongside the safe one",
             "The demo runs both under contention and prints the over-admission. Showing the failure "
             "is more convincing than asserting the fix."),
            ("All four implement one `RateLimiter` interface",
             "Which makes the trade-off table concrete: same call site, four different burst profiles."),
        ],
    ),
    "kv-store": dict(
        title="Key-Value Store with Eviction",
        stars=2,
        tagline="LRU and FIFO behind one policy interface, plus a decorator that adds thread safety.",
        problem=(
            "Design an in-memory key-value cache with a capacity bound, TTL expiry and a pluggable "
            "eviction policy. Then make it safe to share between threads without rewriting it."
        ),
        scope=[
            "get / put / delete with a capacity bound",
            "LRU and FIFO eviction behind one interface",
            "TTL expiry driven by an injectable clock",
            "Hit/miss/eviction/expiry statistics",
            "A synchronized decorator that adds locking without touching the core",
        ],
        out_of_scope=[
            "Persistence and write-ahead logging",
            "Sharding, replication, cluster membership",
        ],
        decisions=[
            ("`SynchronizedKvStore` is a decorator, not a subclass",
             "The unsynchronized store stays simple and fast; callers that need locking wrap it. This "
             "is the cleanest place in the repo to point at the Decorator pattern doing real work."),
            ("`EvictionPolicy` is notified of access, not asked to store data",
             "The policy tracks order; the map stores entries. Keeping the policy free of the payload "
             "is what lets LRU and FIFO share an interface at all."),
            ("`Clock` is an interface with a `ManualClock` implementation",
             "TTL tests that call `Thread.sleep` are slow and flaky. This one steps time by hand."),
        ],
    ),
    "logging-framework": dict(
        title="Logging Framework",
        stars=3,
        tagline="Chain of responsibility for levels, appenders for destinations, and no allocation when a level is off.",
        problem=(
            "Design a logging library: levels, multiple destinations, formatting, and an async path — "
            "without paying for a log statement that is filtered out."
        ),
        scope=[
            "Level filtering with per-logger thresholds",
            "Multiple appenders receiving one event (console, file, async)",
            "Pluggable formatting",
            "Singleton configuration with explicit lifecycle",
            "Proof that a filtered-out debug call allocates nothing",
        ],
        out_of_scope=[
            "Log rotation and retention",
            "Structured/JSON sinks and remote shipping",
        ],
        decisions=[
            ("Level check happens before the `LogEvent` is built",
             "The demo prints that the filtered debug call allocated no event. This is the actual "
             "reason real logging APIs take a lambda or check `isDebugEnabled()` first."),
            ("Appenders are a list, not an inheritance chain",
             "One event fans out to many destinations. `AsyncAppender` wraps another appender rather "
             "than reimplementing it."),
            ("Configuration is a singleton with a visible seam",
             "Because it genuinely is process-global — and the demo shows how to keep that testable "
             "instead of a static field you can never reset."),
        ],
    ),
    "chess": dict(
        title="Chess",
        stars=3,
        tagline="The if-else pyramid and the polymorphic version, running side by side and disagreeing.",
        problem=(
            "Design a chess game: board, pieces, legal move validation, turn order and game termination. "
            "The design pressure is entirely in move validation, which is where the naive solution "
            "collapses into a type switch."
        ),
        scope=[
            "All six piece types with their real movement rules",
            "Blocking, captures and path checks",
            "A naive `instanceof` validator kept alongside the polymorphic one, printing where they differ",
            "A new piece (`Chancellor`) added without editing any existing piece",
            "Move history and a scripted game driver",
        ],
        out_of_scope=[
            "Castling, en passant and promotion",
            "Check/checkmate detection and a real engine",
            "Clocks beyond a scripted stub",
        ],
        decisions=[
            ("Each piece owns its own movement rule",
             "`Piece.legalMoves(board)` is overridden per piece. The alternative — one validator that "
             "switches on piece type — is written out in `NaiveMoveValidator` and the demo prints the "
             "cases where it is simply wrong."),
            ("`Chancellor` is the open/closed proof",
             "A rook+knight compound piece is added as one new file. No existing class changes. That "
             "is the demonstration the interviewer is actually looking for."),
            ("`MoveSource` abstracts who is moving",
             "A scripted player and a greedy engine implement the same interface, so the game loop "
             "does not care whether a human or a bot is on the other side."),
        ],
    ),
    "stack-overflow": dict(
        title="Stack Overflow",
        stars=2,
        tagline="An event bus where reputation and badges are listeners, not `if` statements in the vote handler.",
        problem=(
            "Design a Q&A site: questions, answers, votes, comments, tags, reputation and badges. The "
            "trap is putting reputation arithmetic inside the vote method."
        ),
        scope=[
            "Questions and answers sharing common `Post` machinery",
            "Voting with reputation effects",
            "Accepting an answer",
            "Reputation and badge engines as independent event listeners",
            "Tag-based search",
        ],
        out_of_scope=[
            "Moderation, flags and privileges",
            "Full-text search ranking",
        ],
        decisions=[
            ("Reputation and badges subscribe to a `DomainEvent`",
             "The vote path publishes 'question upvoted' and returns. Adding a badge rule never touches "
             "voting code. This is Observer earning its place rather than being name-dropped."),
            ("`Question` and `Answer` extend a shared `Post`",
             "Votes, scores and authorship are identical; only acceptance differs. The inheritance is "
             "justified by shared behaviour, not by taxonomy."),
            ("The event bus is synchronous and in-process",
             "Stated plainly rather than pretending to be Kafka — and it is the natural place to "
             "discuss what changes if it were not."),
        ],
    ),
    "ride-sharing": dict(
        title="Ride Sharing (Uber / Ola)",
        stars=3,
        tagline="Matching and pricing as two independent strategies over one trip lifecycle.",
        problem=(
            "Design ride hailing: riders request, drivers are matched, a fare is computed, and the trip "
            "moves through a lifecycle. Matching and pricing change independently and constantly, so "
            "they cannot be baked into the service."
        ),
        scope=[
            "Driver matching with a distance bound (nearest-first and top-rated)",
            "Standard and surge fare strategies",
            "The full trip state machine, with illegal transitions rejected",
            "Driver availability changing as trips start and end",
        ],
        out_of_scope=[
            "Real geospatial indexing — distance is straight-line",
            "Routing, ETAs and live tracking",
            "Payments and driver payouts",
        ],
        decisions=[
            ("`DriverMatcher` and `FareStrategy` are separate interfaces",
             "Surge pricing and 'match the highest-rated driver' are different business decisions made "
             "by different teams. One interface for both would couple them forever."),
            ("`TripState` transitions are validated, not assumed",
             "You cannot complete a trip that was never started. The demo attempts an illegal "
             "transition and prints the refusal."),
            ("Distance is explicitly straight-line",
             "Naming the simplification is better than hiding it. It is also the natural bridge to "
             "the 'how would you scale matching?' follow-up."),
        ],
    ),
    "food-delivery": dict(
        title="Food Delivery (Swiggy / Zomato)",
        stars=2,
        tagline="Restaurant search, cart, and partner assignment with a real distance bound.",
        problem=(
            "Design food delivery: browse nearby restaurants, build an order from a menu, then assign a "
            "delivery partner and move the order through its lifecycle."
        ),
        scope=[
            "Location-bounded restaurant search",
            "Menus, cart building and order totals",
            "Partner assignment with a maximum distance, and what happens when nobody is in range",
            "The order status lifecycle end to end",
        ],
        out_of_scope=[
            "Payments and refunds",
            "Live tracking and route optimisation",
            "Ratings and reviews",
        ],
        decisions=[
            ("`PartnerAssignment` is a strategy with a stated distance bound",
             "The demo includes an order with no partner in range, which is the case naive "
             "implementations forget until it happens in production."),
            ("Money is a value object shared across the module",
             "Order totals, item prices and charges all use it, so rounding happens in exactly one place."),
            ("Order status is an enum with guarded transitions",
             "Delivery cannot precede pickup, and the code enforces it rather than trusting callers."),
        ],
    ),
    "hotel-management": dict(
        title="Hotel Management",
        stars=2,
        tagline="You reserve a room *type*, not a room number — which is the whole insight.",
        problem=(
            "Design hotel reservations: search availability for a date range, quote a price, hold a "
            "booking, check in and check out."
        ),
        scope=[
            "Availability by room type over a date range",
            "Per-night rate plans, including different rates on different nights",
            "Reservation lifecycle through check-in and check-out",
            "Overbooking prevented by counting inventory, not rooms",
        ],
        out_of_scope=[
            "Payments, deposits and cancellation fees",
            "Housekeeping and maintenance states beyond a ready flag",
            "Multi-property chains",
        ],
        decisions=[
            ("Reservations hold a room *type*, and a specific room is assigned at check-in",
             "This is how hotels actually work, and it is the difference between an implementation that "
             "can sell its last room and one that fragments inventory into unsellable gaps."),
            ("`DateRange` is a value object with real overlap logic",
             "Half-open ranges mean a checkout on the 13th and a checkin on the 13th do not collide. "
             "Off-by-one here is the classic bug in this question."),
            ("Rates are per night, not per stay",
             "Because weekend pricing exists. A single nightly rate cannot express it."),
        ],
    ),
    "car-rental": dict(
        title="Car Rental",
        stars=2,
        tagline="Cross-branch pickups, add-on charges, and rates that vary by duration.",
        problem=(
            "Design car rental: search a fleet by type and date range at a branch, reserve, add extras, "
            "then price the rental on return."
        ),
        scope=[
            "Fleet search by vehicle type, branch and date range",
            "Reservations with pickup and drop-off branches that may differ",
            "Add-on charges (waivers, extras) composed onto the base rate",
            "Daily/weekly rate strategies",
        ],
        out_of_scope=[
            "Payments, damage claims and insurance underwriting",
            "Dynamic pricing and fleet rebalancing",
        ],
        decisions=[
            ("`Charge` composes rather than concatenating strings",
             "The base rate and each add-on are separate charges that sum into a total, so the receipt "
             "can itemise without re-deriving anything."),
            ("`RateStrategy` covers duration tiers",
             "A seven-day rental is not seven daily rentals; the strategy is where that lives."),
            ("Vehicles are searched by type and availability window, not by identity",
             "Same reasoning as the hotel: booking a category, not a serial number."),
        ],
    ),
    "meeting-scheduler": dict(
        title="Meeting Scheduler",
        stars=2,
        tagline="Half-open intervals, so back-to-back meetings do not falsely collide.",
        problem=(
            "Design meeting room booking: find a room that fits the attendees, book a slot, reject "
            "overlaps, and suggest free slots."
        ),
        scope=[
            "Room booking with capacity checks",
            "Overlap rejection using half-open intervals",
            "Free-slot search across rooms",
            "Attendee lists and per-room agendas",
        ],
        out_of_scope=[
            "Calendar invitations and notifications",
            "Recurring-meeting expansion beyond the basic model",
            "Time zone conversion for attendees",
        ],
        decisions=[
            ("`TimeSlot` overlap is half-open: `[start, end)`",
             "The demo prints `[10:00,11:00).overlaps([11:00,12:00)) = false`. Getting this wrong makes "
             "every back-to-back booking fail, and it is the single most common bug in this question."),
            ("Booking returns a `BookingResult`, not a boolean",
             "A rejection carries *which* meeting it collided with. A boolean cannot explain itself."),
            ("Capacity is checked at booking time",
             "A six-person meeting cannot take the two-person room, and the refusal says why."),
        ],
    ),
    "vending-machine": dict(
        title="Vending Machine",
        stars=1,
        tagline="The cleanest State machine in the repo — a good first read.",
        problem=(
            "Design a vending machine: accept coins, select an item, dispense, return change, and refuse "
            "everything that does not make sense in the current state."
        ),
        scope=[
            "Coin insertion and running balance",
            "Item selection with stock and funds checks",
            "Dispensing and change return",
            "A state machine that refuses out-of-order operations",
        ],
        out_of_scope=[
            "Card payments",
            "Restocking workflows and telemetry",
        ],
        decisions=[
            ("`VendingState` is an explicit state machine",
             "Selecting before paying is refused by the state, not by a scattered set of `if` guards. "
             "This is the smallest system in the repo where State clearly beats booleans."),
            ("Money is integer minor units",
             "Change calculation with `double` produces off-by-one-paise bugs that are invisible until "
             "someone counts the till."),
        ],
    ),
    "atm": dict(
        title="ATM",
        stars=2,
        tagline="A state machine with a PIN attempt counter and a dispenser that can run out of notes.",
        problem=(
            "Design an ATM: card in, PIN, balance/withdraw/deposit, cash dispensing by denomination, "
            "card out — with every operation refused unless the machine is in the right state."
        ),
        scope=[
            "Card and PIN authentication with a limited attempt count",
            "Withdrawal, deposit and balance enquiry",
            "Note-level cash dispensing that can fail on denominations",
            "State-guarded operations with explicit refusals",
        ],
        out_of_scope=[
            "Network authorisation against a real bank",
            "Cheque deposits and receipt printing",
        ],
        decisions=[
            ("The state machine is the design",
             "Every refusal in the demo output is the state rejecting an operation, not a validation "
             "helper. That is what makes the flow auditable."),
            ("The dispenser can fail even when the balance is sufficient",
             "Asking for ₹1,300 from a machine with only ₹500 and ₹2,000 notes fails, and it fails for "
             "a different reason than insufficient funds. Conflating the two is the common bug."),
            ("PIN attempts are counted on the card, not the session",
             "Which is why re-inserting the card does not reset them."),
        ],
    ),
    "restaurant": dict(
        title="Restaurant Management",
        stars=2,
        tagline="Table states, order lifecycle, listeners for the kitchen, and split billing.",
        problem=(
            "Design restaurant operations: seat parties at tables, take orders, fire them to the "
            "kitchen, and produce a bill that can be split."
        ),
        scope=[
            "Table states (free / held for a reservation / seated) with guarded transitions",
            "Reservations that block walk-ins on a held table",
            "Order lifecycle with listeners notified on change",
            "Billing with split policies",
        ],
        out_of_scope=[
            "Inventory depletion and supplier ordering",
            "Staff scheduling and payroll",
        ],
        decisions=[
            ("A table that is FREE cannot have an order",
             "The demo attempts it and prints the refusal. Modelling table state properly removes a "
             "whole class of impossible data."),
            ("`OrderListener` decouples the kitchen from the order",
             "The order does not know a kitchen display exists; it announces state changes."),
            ("`SplitPolicy` is pluggable",
             "Split-by-head and split-by-item are different rules over the same bill."),
        ],
    ),
    "amazon-shopping": dict(
        title="Amazon-style Shopping",
        stars=3,
        tagline="Prices freeze and stock is reserved at checkout — the part most implementations skip.",
        problem=(
            "Design an e-commerce flow: catalogue, cart, checkout, inventory reservation and order "
            "lifecycle, with two customers competing for the last unit."
        ),
        scope=[
            "Catalogue with sellers and stock levels",
            "Carts per customer with subtotals",
            "Checkout that freezes prices and reserves units for a hold window",
            "Order state machine through payment and fulfilment",
            "Two customers racing for the last unit in stock",
        ],
        out_of_scope=[
            "Real payment processing — the gateway is a stub",
            "Shipping, returns and refunds",
            "Recommendations and search ranking",
        ],
        decisions=[
            ("Checkout snapshots the price onto the order line",
             "If the seller changes the price mid-checkout, the customer pays what they were shown. "
             "Reading price from the product at payment time is a real bug, and the demo exercises it."),
            ("Stock is *reserved*, not decremented at add-to-cart",
             "Reservation with an expiry is what stops one abandoned cart from making an item "
             "permanently unbuyable."),
            ("`OrderState` transitions are explicit",
             "Shipping an unpaid order is refused by the model."),
        ],
    ),
    "blackjack": dict(
        title="Blackjack",
        stars=2,
        tagline="The ace problem: one hand, three totals, and why `Card.value() -> int` is wrong.",
        problem=(
            "Design a blackjack table: shoe, hands, dealer policy, player decisions and payouts. The "
            "modelling trap is the ace, which is worth 1 or 11 depending on the rest of the hand."
        ),
        scope=[
            "Hand evaluation with soft/hard totals and ace demotion",
            "Dealer policy as a strategy (stand on soft 17, etc.)",
            "Player decision-making behind an interface",
            "A stacked shoe so every rule scenario is reproducible",
            "Payouts including blackjack and push",
        ],
        out_of_scope=[
            "Splitting, doubling down and insurance",
            "Card counting and shoe penetration",
        ],
        decisions=[
            ("Value belongs to the *hand*, not the card",
             "The demo prints what a naive `Card.value() -> int` model reports (bust) against what the "
             "hand actually holds (still playing). This single comparison is the lesson."),
            ("`DealerPolicy` and `PlayerBrain` are separate interfaces",
             "House rules and player decisions change independently."),
            ("The shoe is stacked for the demo",
             "Deterministic output beats a random deal you cannot reason about."),
        ],
    ),
    "snake-ladder": dict(
        title="Snake and Ladder",
        stars=1,
        tagline="A tiny board game whose only real design decision is making the dice injectable.",
        problem=(
            "Design snakes and ladders: a board with jumps, players taking turns, dice rolls, and a "
            "winner. Small enough to finish, big enough to show turn handling and testability."
        ),
        scope=[
            "Board with snakes and ladders as a single `Jump` abstraction",
            "Turn order and win detection",
            "Standard, loaded and scripted dice",
            "A full seeded game printed move by move",
        ],
        out_of_scope=[
            "Multiple dice variants beyond the three shown",
            "Networked or persisted games",
        ],
        decisions=[
            ("Snakes and ladders are one `Jump` type",
             "They are the same thing with a different sign. Two classes here is duplication dressed "
             "up as domain modelling."),
            ("`Dice` is an interface",
             "`ScriptedDice` is what makes the game deterministic under test. This is the smallest "
             "possible demonstration of dependency injection paying for itself."),
        ],
    ),
    "tic-tac-toe": dict(
        title="Tic Tac Toe",
        stars=1,
        tagline="Two win-check implementations behind one interface — O(n²) scan vs O(1) counters.",
        problem=(
            "Design tic-tac-toe: board, moves, win and draw detection. The design interest is entirely "
            "in how you detect a win, and whether that choice is swappable."
        ),
        scope=[
            "N×N board with move validation",
            "Two `WinChecker` implementations: full scan and incremental counters",
            "Draw detection",
            "Pluggable move strategies for automated play",
        ],
        out_of_scope=[
            "Minimax or any real AI",
            "Persistence and networked play",
        ],
        decisions=[
            ("`WinChecker` has two implementations that must agree",
             "`ScanWinChecker` is obviously correct; `CounterWinChecker` is fast. Keeping both behind "
             "one interface makes the optimisation reviewable instead of a leap of faith."),
            ("The board validates moves; the game owns turn order",
             "Two responsibilities, two objects. Fusing them is what makes this question's naive "
             "solution hard to extend to a 4×4 board."),
        ],
    ),

    # ---------------- concepts ----------------
    "solid-drill": dict(
        title="SOLID Drill",
        stars=1,
        category="concept",
        tagline="Five rounds, one principle each, violation and fix side by side.",
        problem=(
            "One runnable drill per SOLID principle. Each round prints the violation's consequence "
            "first, then the same scenario after the fix."
        ),
        scope=[
            "SRP — an invoice class that also formats and persists",
            "OCP — a shipping calculator that must be edited for every new option",
            "LSP — a subtype that breaks its parent's contract",
            "ISP — a fat interface forcing empty implementations",
            "DIP — a high-level policy nailed to a concrete detail",
        ],
        out_of_scope=[],
        decisions=[
            ("Each principle is shown by its failure, not its definition",
             "The violated version runs and produces a visibly wrong or brittle result before the fix "
             "is introduced."),
        ],
    ),
    "oop-mechanics": dict(
        title="OOP Mechanics",
        stars=2,
        category="concept",
        tagline="Overloading vs overriding, access, init order, and the compile errors Java gives you.",
        problem=(
            "The Java language mechanics that LLD interviews probe directly: which overload the "
            "compiler picks, what dynamic dispatch actually does, constructor and initialiser order, "
            "and why multiple class inheritance is refused."
        ),
        scope=[
            "Overload resolution across int / long / Integer / varargs",
            "Static type vs runtime type in dispatch",
            "Access modifiers across packages",
            "Constructor chaining and initialisation order",
            "The diamond problem and Java's interface-default resolution",
        ],
        out_of_scope=[],
        decisions=[
            ("The `broken/` folder is meant to fail compilation",
             "Those files are the lesson — each one is a specific compiler error you should be able to "
             "predict and explain. They are excluded from the build."),
            ("Every claim is printed by a running program",
             "Overload resolution is notoriously easy to get wrong from memory."),
        ],
    ),
    "creational-selector": dict(
        title="Creational Pattern Selector",
        stars=1,
        category="concept",
        tagline="Singleton, simple factory, factory method, abstract factory and builder — in one run, so you can compare.",
        problem=(
            "The five creational approaches applied to the same reporting domain, so the difference "
            "between them is visible rather than definitional."
        ),
        scope=[
            "Singleton and its injected alternative",
            "Simple factory vs factory method",
            "Abstract factory for a family of related products",
            "Builder for many optional parameters",
        ],
        out_of_scope=[],
        decisions=[
            ("One domain, five constructions",
             "Most pattern catalogues change the example with the pattern, which hides the actual "
             "selection criteria. Here only the construction mechanism changes."),
        ],
    ),
    "patterns-catalog": dict(
        title="Pattern Catalogue",
        stars=2,
        category="concept",
        tagline="The remaining GoF patterns as compact, runnable demos.",
        problem=(
            "Command, Template Method, Facade, Composite, Bridge, Flyweight, Prototype, Iterator, "
            "Mediator, Memento and Visitor — the patterns that come up in follow-up questions rather "
            "than as the main design."
        ),
        scope=[
            "Command and Template Method",
            "Facade and Composite",
            "Bridge, Flyweight and Prototype",
            "Iterator, Mediator, Memento and Visitor",
        ],
        out_of_scope=[],
        decisions=[
            ("Each file is independently runnable",
             "These are reference demos to reread before an interview, not a framework."),
        ],
        multi_main=True,
    ),
    "sealed-types": dict(
        title="Sealed Types & Exhaustive Switch",
        stars=2,
        category="concept",
        tagline="A closed type hierarchy the compiler can check for you.",
        problem=(
            "Sealed interfaces let you model a closed set of alternatives — payment methods, order "
            "states — and get a compile error when a switch forgets one."
        ),
        scope=[
            "A sealed `PaymentMethod` with a fixed permits list",
            "Exhaustive switch with no default clause",
            "State modelling with sealed types",
            "A non-exhaustive switch kept as a deliberate compile failure",
        ],
        out_of_scope=[],
        decisions=[
            ("No `default` clause on purpose",
             "A default would silence exactly the error you want. Adding a new payment method should "
             "break the build in every place that must handle it."),
            ("This folder needs JDK 22+",
             "It uses unnamed variables (`case Card _`), which are preview in 21 and final in 22. "
             "Everything else in the repo compiles on 21."),
        ],
    ),
    "immutability": dict(
        title="Immutability & Defensive Copies",
        stars=1,
        category="concept",
        tagline="Two live leaks through a getter, then the fix.",
        problem=(
            "An 'immutable' class that hands out its internal collection is not immutable. This shows "
            "both directions of the leak actually mutating state, then the copy-in/copy-out fix."
        ),
        scope=[
            "A getter leak: caller clears the internal list",
            "A constructor leak: caller mutates the list they passed in",
            "Copy-in, unmodifiable-out as the fix",
            "An immutable money value object",
        ],
        out_of_scope=[],
        decisions=[
            ("The leaks are demonstrated, not described",
             "The demo prints the playlist changing size with nobody calling a setter."),
        ],
    ),
    "equality-contracts": dict(
        title="equals / hashCode Contracts",
        stars=1,
        category="concept",
        tagline="`equals` says yes, the HashSet says no — and why.",
        problem=(
            "The equals/hashCode contract, shown by breaking it: a class with `equals` but no "
            "`hashCode` silently fails in every hash-based collection."
        ),
        scope=[
            "`equals` without `hashCode` losing lookups in HashSet and HashMap",
            "The same run with `hashCode` present",
            "Mutable keys corrupting a map after insertion",
        ],
        out_of_scope=[],
        decisions=[
            ("The failure is printed, not asserted",
             "`booked.contains(b) = false` right after `a.equals(b) = true` is more memorable than the "
             "contract stated in prose."),
            ("The mutable-key case is included",
             "It is the version of this bug that survives code review, because `hashCode` *is* there."),
        ],
    ),
    "exceptions-design": dict(
        title="Exception Design",
        stars=2,
        category="concept",
        tagline="A swallowed exception charges a customer and parks their car nowhere.",
        problem=(
            "Checked vs unchecked, exception hierarchies, and what actually happens when you catch and "
            "continue — shown on a parking domain small enough to audit line by line."
        ),
        scope=[
            "A domain exception hierarchy",
            "A `SloppyGate` that swallows failures and a `StrictGate` that does not",
            "The resulting inconsistent state, printed",
            "Where to translate exceptions at a boundary",
        ],
        out_of_scope=[],
        decisions=[
            ("The swallowed-exception run comes first",
             "It ends with a car charged, parked nowhere, and occupancy that does not match reality. "
             "The fix is only convincing after you have seen that."),
            ("Exceptions carry domain data",
             "`LotFullException` knows which size was requested, so the caller can act on it."),
        ],
    ),
    "collections-choice": dict(
        title="Choosing a Collection",
        stars=1,
        category="concept",
        tagline="Same six entries, three maps, three different orders.",
        problem=(
            "Which collection to reach for, demonstrated by loading identical data into each and "
            "printing what comes out."
        ),
        scope=[
            "HashMap vs LinkedHashMap vs TreeMap ordering",
            "List scan vs map lookup cost",
            "An LRU cache built on `LinkedHashMap`",
        ],
        out_of_scope=[],
        decisions=[
            ("Ordering is shown side by side",
             "The three orders from identical input is the fastest way to make the difference stick."),
        ],
    ),
}

# Patterns each folder actually demonstrates in code — verified against the sources,
# not aspirational. A pattern is listed only where it is doing real work.
PATTERNS: dict[str, list[str]] = {
    "amazon-shopping": ["State"],
    "atm": ["State"],
    "blackjack": ["Strategy"],
    "car-rental": ["Strategy", "Decorator"],
    "chess": ["Strategy"],
    "elevator": ["Strategy"],
    "food-delivery": ["Strategy", "State"],
    "hotel-management": ["Value Object"],
    "kv-store": ["Strategy", "Decorator"],
    "logging-framework": ["Chain of Responsibility", "Decorator", "Singleton"],
    "meeting-scheduler": ["Value Object"],
    "movie-booking": ["State"],
    "parking-lot": ["Strategy"],
    "rate-limiter": ["Strategy"],
    "restaurant": ["State", "Observer", "Strategy"],
    "ride-sharing": ["Strategy", "State"],
    "snake-ladder": ["Strategy"],
    "splitwise": ["Strategy"],
    "stack-overflow": ["Observer"],
    "tic-tac-toe": ["Strategy"],
    "vending-machine": ["State"],
    "collections-choice": [],
    "creational-selector": [
        "Singleton", "Simple Factory", "Factory Method", "Abstract Factory", "Builder",
    ],
    "equality-contracts": [],
    "exceptions-design": [],
    "immutability": ["Value Object"],
    "oop-mechanics": [],
    "patterns-catalog": [
        "Command", "Template Method", "Facade", "Composite", "Bridge", "Flyweight",
        "Prototype", "Iterator", "Mediator", "Memento", "Visitor",
    ],
    "sealed-types": [],
    "solid-drill": [],
}

# Where each pattern is worth reading first, and what it is doing there.
PATTERN_NOTES: dict[str, str] = {
    "Strategy": "The workhorse. One decision that varies, lifted behind an interface so the "
                "caller never branches on it.",
    "State": "When an object's legal operations change with its own state, and a pile of "
             "booleans stops being able to express it.",
    "Observer": "One thing happens; several unrelated things need to react — without the "
                "publisher knowing any of them exist.",
    "Decorator": "Add behaviour by wrapping, so the wrapped class stays simple and callers "
                 "opt in to the cost.",
    "Chain of Responsibility": "A request walks a chain until something deals with it.",
    "Singleton": "Genuinely process-global state — and how to keep it testable anyway.",
    "Value Object": "Not a GoF pattern, but the one that prevents the most bugs here: small "
                    "immutable types with real equality, so money and date ranges cannot go wrong.",
}


# --------------------------------------------------------------------------
# Java parsing
# --------------------------------------------------------------------------

BLOCK_COMMENT = re.compile(r"/\*.*?\*/", re.S)
LINE_COMMENT = re.compile(r"//[^\n]*")
STRING_LIT = re.compile(r'"(?:\\.|[^"\\])*"')
CHAR_LIT = re.compile(r"'(?:\\.|[^'\\])'")

TYPE_DECL = re.compile(
    r"(?:^|\n)[ \t]*(?:@\w+[ \t]*)*"
    r"(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed)[ \t]+)*"
    r"\b(class|interface|enum|record)\s+(\w+)"
    r"([^{;]*)",
    re.M,
)

JAVA_BUILTINS = {
    "String", "Integer", "Long", "Double", "Boolean", "Object", "List", "ArrayList",
    "Map", "HashMap", "LinkedHashMap", "TreeMap", "Set", "HashSet", "LinkedHashSet",
    "TreeSet", "Deque", "ArrayDeque", "Queue", "Optional", "BigDecimal", "LocalDate",
    "LocalDateTime", "LocalTime", "Duration", "Instant", "DayOfWeek", "Comparator",
    "Collection", "Iterator", "Iterable", "Thread", "Random", "StringBuilder",
    "Exception", "RuntimeException", "IllegalStateException", "IllegalArgumentException",
    "AtomicInteger", "AtomicLong", "ConcurrentHashMap", "ReentrantLock", "Lock",
    "ExecutorService", "CountDownLatch", "Executors", "Collections", "Arrays", "Math",
    "System", "Number", "Character", "Byte", "Short", "Float", "Void", "Class",
    "Function", "Supplier", "Consumer", "Predicate", "BiFunction", "UnaryOperator",
    "Stream", "Collectors", "UUID", "Objects", "Entry", "Record", "Enum", "Throwable",
    "ChronoUnit", "TemporalAdjusters", "ZoneId", "Period", "ScheduledExecutorService",
}


def strip_noise(src: str) -> str:
    src = BLOCK_COMMENT.sub(" ", src)
    src = LINE_COMMENT.sub(" ", src)
    src = STRING_LIT.sub('""', src)
    src = CHAR_LIT.sub("' '", src)
    return src


def parse_java(files: list[Path]) -> dict:
    """Return {types: {name: kind}, extends: [(child,parent)], implements: [...], assoc: [...]}"""
    types: dict[str, str] = {}
    raw_headers: list[tuple[str, str]] = []
    bodies: dict[str, str] = {}

    for f in files:
        try:
            src = strip_noise(f.read_text(encoding="utf-8", errors="replace"))
        except OSError:
            continue
        for kind, name, header in TYPE_DECL.findall(src):
            types[name] = kind
            raw_headers.append((name, header))
        bodies[f.name] = src

    known = set(types)
    ext: list[tuple[str, str]] = []
    impl: list[tuple[str, str]] = []

    for name, header in raw_headers:
        header = re.sub(r"<[^<>]*>", "", header)
        m = re.search(r"\bextends\s+([\w\s,]+?)(?:\bimplements\b|\bpermits\b|$)", header)
        if m:
            for p in m.group(1).split(","):
                p = p.strip()
                if p in known and p != name:
                    ext.append((name, p))
        m = re.search(r"\bimplements\s+([\w\s,]+?)(?:\bpermits\b|$)", header)
        if m:
            for p in m.group(1).split(","):
                p = p.strip()
                if p in known and p != name:
                    impl.append((name, p))
        m = re.search(r"\bpermits\s+([\w\s,]+)$", header)
        if m:
            for p in m.group(1).split(","):
                p = p.strip()
                if p in known and p != name:
                    impl.append((p, name))

    # associations from field declarations
    assoc: set[tuple[str, str]] = set()
    field_re = re.compile(
        r"\b(?:private|protected|public)\s+(?:static\s+)?(?:final\s+)?"
        r"([\w.]+)\s*(?:<([^<>]*)>)?\s+\w+\s*[;=]"
    )
    for f in files:
        src = bodies.get(f.name)
        if src is None:
            continue
        owner = f.stem
        if owner not in types:
            continue
        for base, generics in field_re.findall(src):
            base = base.split(".")[-1]
            candidates = [base] + re.findall(r"\w+", generics or "")
            for c in candidates:
                if c in known and c != owner and c not in JAVA_BUILTINS:
                    assoc.add((owner, c))

    inherit_pairs = set(ext) | set(impl) | {(b, a) for a, b in impl}
    assoc = {p for p in assoc if p not in inherit_pairs and (p[1], p[0]) not in inherit_pairs}

    return dict(types=types, extends=ext, implements=impl, assoc=sorted(assoc))


def mermaid(parsed: dict) -> str:
    types = {n: k for n, k in parsed["types"].items() if n not in DRIVER_TYPES}
    if not types:
        return ""
    lines = ["classDiagram", "    direction LR"]
    for name in sorted(types):
        kind = types[name]
        if kind in ("interface", "enum", "record"):
            lines.append(f"    class {name} {{")
            lines.append(f"        <<{kind}>>")
            lines.append("    }")
        else:
            lines.append(f"    class {name}")
    ext_pairs = set(parsed["extends"])
    for child, parent in sorted(ext_pairs):
        if child in types and parent in types:
            lines.append(f"    {parent} <|-- {child}")
    # A sealed class lists its subclasses via `permits` as well as the subclass's
    # `extends`; emit that relationship once, as inheritance.
    for child, parent in sorted(set(parsed["implements"]) - ext_pairs):
        if child in types and parent in types:
            lines.append(f"    {parent} <|.. {child}")
    for a, b in parsed["assoc"]:
        if a in types and b in types:
            lines.append(f"    {a} --> {b}")
    return "\n".join(lines)


# --------------------------------------------------------------------------
# compile + run
# --------------------------------------------------------------------------

def java_files(d: Path, include_broken: bool = False) -> list[Path]:
    out = [p for p in sorted(d.rglob("*.java"))]
    if not include_broken:
        out = [p for p in out if "broken" not in p.parts]
    return out


def compile_and_run(d: Path, main_class: str) -> tuple[str, str]:
    """Returns (status, output). status is 'ok' or an error description."""
    files = java_files(d)
    if not files:
        return "skip", ""
    with tempfile.TemporaryDirectory() as tmp:
        cp = Path(tmp) / "classes"
        r = subprocess.run(
            [str(JAVAC), "-d", str(cp)] + [str(f) for f in files],
            capture_output=True, text=True,
        )
        if r.returncode != 0:
            return "compile-failed", r.stderr.strip()[:2000]
        r = subprocess.run(
            [str(JAVA), "-cp", str(cp), main_class],
            capture_output=True, text=True, timeout=120, cwd=tmp,
        )
        if r.returncode != 0:
            return "run-failed", (r.stdout + r.stderr).strip()[:2000]
        return "ok", r.stdout.rstrip()


def mains_in(p: Path) -> list[str]:
    """Fully-qualified names of every class in this file declaring a main method.

    The class holding main is not always the file stem — a file can hold several
    top-level classes with the demo entry point in the last one.
    """
    txt = p.read_text(encoding="utf-8", errors="replace")
    src = strip_noise(txt)
    m = re.search(r"^\s*package\s+([\w.]+)\s*;", src, re.M)
    pkg = m.group(1) + "." if m else ""

    # Only top-level (brace depth 0) type declarations can be launched as `java Name`.
    # A nested record/class declared just above main would otherwise win on position alone.
    depth = 0
    top_level: list[tuple[int, str]] = []
    decl_at = {mm.start(): mm.group(2) for mm in TYPE_DECL.finditer(src)}
    for i, ch in enumerate(src):
        if i in decl_at and depth == 0:
            top_level.append((i, decl_at[i]))
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth = max(0, depth - 1)

    found: list[str] = []
    for mm in re.finditer(r"static\s+void\s+main\s*\(\s*String", src):
        enclosing = None
        for pos, name in top_level:
            if pos < mm.start():
                enclosing = name
            else:
                break
        if enclosing and pkg + enclosing not in found:
            found.append(pkg + enclosing)
    return found


def compile_and_run_many(d: Path, entries: list[tuple[Path, str]]) -> tuple[str, str]:
    """Compile the folder once, then run every entry point, concatenating output."""
    files = java_files(d)
    if not files:
        return "skip", ""
    with tempfile.TemporaryDirectory() as tmp:
        cp = Path(tmp) / "classes"
        r = subprocess.run(
            [str(JAVAC), "-d", str(cp)] + [str(f) for f in files],
            capture_output=True, text=True,
        )
        if r.returncode != 0:
            return "compile-failed", r.stderr.strip()[:2000]
        chunks: list[str] = []
        for path, cls in entries:
            r = subprocess.run(
                [str(JAVA), "-cp", str(cp), cls],
                capture_output=True, text=True, timeout=120, cwd=tmp,
            )
            if r.returncode != 0:
                return "run-failed", f"{cls}: {(r.stdout + r.stderr).strip()[:800]}"
            chunks.append(f"$ java {cls}      # {path.name}\n{r.stdout.rstrip()}")
        return "ok", "\n\n".join(chunks)


def detect_main(d: Path) -> str | None:
    for p in java_files(d):
        got = mains_in(p)
        if got:
            return got[0]
    return None


def detect_all_mains(d: Path) -> list[tuple[Path, str]]:
    out: list[tuple[Path, str]] = []
    for p in java_files(d):
        for cls in mains_in(p):
            out.append((p, cls))
    return out


# --------------------------------------------------------------------------
# rendering
# --------------------------------------------------------------------------

def stars(n: int) -> str:
    return "★" * n + "☆" * (3 - n)


def cta(slug: str) -> str:
    return (
        "---\n\n"
        f"*Part of [Low-Level Design in Java](../../README.md). "
        f"Each system here is built step by step — requirements, class diagram, then code — in "
        f"[{COURSE_NAME}]({COURSE_URL}). "
        f"For the distributed-systems half of the interview, see "
        f"[{HLD_COURSE_NAME}]({HLD_COURSE_URL}).*\n"
    )


def render_system(slug: str, d: Path, meta: dict, run_status: str, run_output: str) -> str:
    parsed = parse_java(java_files(d))
    files = java_files(d)
    n_types = len([t for t in parsed["types"] if t not in DRIVER_TYPES])
    diagram = mermaid(parsed)
    is_concept = meta.get("category") == "concept"
    rel_root = "../.." if True else ""

    out: list[str] = []
    out.append(f"# {meta['title']}")
    out.append("")
    out.append(f"> {meta['tagline']}")
    out.append("")
    pats = PATTERNS.get(slug, [])
    header = (
        f"**Difficulty** {stars(meta['stars'])} · **{len(files)} files** · "
        f"**{n_types} types** · compiles and runs on JDK 25"
    )
    if pats:
        header += " · **Patterns:** " + ", ".join(pats)
    out.append(header)
    out.append("")
    out.append("## The problem")
    out.append("")
    out.append(meta["problem"])
    out.append("")

    if meta.get("scope"):
        out.append("## What this implementation covers")
        out.append("")
        for s in meta["scope"]:
            out.append(f"- {s}")
        out.append("")

    if meta.get("out_of_scope"):
        out.append("## Deliberately out of scope")
        out.append("")
        for s in meta["out_of_scope"]:
            out.append(f"- {s}")
        out.append("")
        out.append(
            "*Naming what you cut, and why, is worth more in an interview than quietly "
            "implementing more.*"
        )
        out.append("")

    if diagram:
        out.append("## Class diagram")
        out.append("")
        out.append("```mermaid")
        out.append(diagram)
        out.append("```")
        out.append("")
        out.append("<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>")
        out.append("")

    if meta.get("decisions"):
        out.append("## Design decisions worth defending")
        out.append("")
        for head, body in meta["decisions"]:
            out.append(f"**{head}**")
            out.append("")
            out.append(body)
            out.append("")

    out.append("## Run it")
    out.append("")
    main_class = detect_main(d) or "Main"
    if meta.get("multi_main"):
        out.append("Each file in this folder has its own `main`. For example:")
        out.append("")
        out.append("```bash")
        out.append(f"cd {'concepts' if is_concept else 'case-studies'}/{slug}")
        out.append("javac -d out *.java")
        out.append(f"java -cp out {main_class.split('.')[-1]}")
        out.append("```")
    else:
        out.append("```bash")
        out.append(f"cd {'concepts' if is_concept else 'case-studies'}/{slug}")
        if any("src" in p.parts for p in files):
            out.append("javac -d out $(find src -name '*.java')")
        else:
            out.append("javac -d out $(find . -name '*.java')")
        out.append(f"java -cp out {main_class}")
        out.append("```")
    out.append("")

    if run_status == "ok" and run_output:
        shown = run_output.splitlines()
        truncated = False
        if len(shown) > 60:
            shown = shown[:60]
            truncated = True
        out.append("<details>")
        out.append("<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>")
        out.append("")
        out.append("```text")
        out.extend(shown)
        if truncated:
            out.append("...")
            out.append(f"[{len(run_output.splitlines()) - 60} more lines — run it yourself]")
        out.append("```")
        out.append("")
        out.append("</details>")
        out.append("")

    if (d / "broken").is_dir():
        out.append("## About `broken/`")
        out.append("")
        out.append(
            "The files in `broken/` **do not compile on purpose** — each one is a specific compiler "
            "error worth being able to predict. They are excluded from the build."
        )
        out.append("")

    out.append(cta(slug))
    return "\n".join(out)


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--no-run", action="store_true", help="skip compiling and running the demos")
    args = ap.parse_args()

    if not args.no_run and not JAVAC.exists():
        print(f"javac not found at {JAVAC}. Set JAVA_HOME or pass --no-run.", file=sys.stderr)
        return 1

    rows_cases: list[tuple] = []
    rows_concepts: list[tuple] = []
    problems: list[str] = []

    for group, folder in (("case-studies", ROOT / "case-studies"), ("concepts", ROOT / "concepts")):
        for d in sorted(folder.iterdir()):
            if not d.is_dir():
                continue
            slug = d.name
            meta = CATALOG.get(slug)
            if meta is None:
                problems.append(f"no CATALOG entry for {group}/{slug}")
                continue

            status, output = ("skip", "")
            if not args.no_run:
                if meta.get("multi_main"):
                    entries = detect_all_mains(d)
                    if entries:
                        status, output = compile_and_run_many(d, entries)
                else:
                    mc = detect_main(d)
                    if mc:
                        status, output = compile_and_run(d, mc)
                if status not in ("ok", "skip"):
                    problems.append(f"{group}/{slug}: {status}\n{output[:400]}")

            (d / "README.md").write_text(
                render_system(slug, d, meta, status, output), encoding="utf-8"
            )

            parsed = parse_java(java_files(d))
            n_types = len([t for t in parsed["types"] if t not in DRIVER_TYPES])
            row = (slug, meta["title"], meta["stars"], meta["tagline"], n_types, group)
            (rows_concepts if group == "concepts" else rows_cases).append(row)
            print(f"  {group}/{slug:22s} {status:14s} {n_types:3d} types")

    write_root_readme(rows_cases, rows_concepts)
    write_patterns_index(rows_cases + rows_concepts)
    print(f"\nwrote {len(rows_cases)} case studies + {len(rows_concepts)} concepts")
    if problems:
        print("\nPROBLEMS:")
        for p in problems:
            print("  - " + p)
        return 1
    return 0


def write_patterns_index(rows: list[tuple]) -> None:
    """Pattern -> the folders where it is actually doing work."""
    title_of = {slug: title for slug, title, *_ in rows}
    group_of = {slug: group for slug, _t, _s, _tag, _n, group in rows}

    by_pattern: dict[str, list[str]] = {}
    for slug, pats in PATTERNS.items():
        for p in pats:
            by_pattern.setdefault(p, []).append(slug)

    t = []
    t.append("# Where each pattern actually appears")
    t.append("")
    t.append(
        "A pattern is listed here only where it is load-bearing — where removing it would force "
        "the code back into a branch on type. Patterns named but not used are worse than no "
        "patterns at all, in this repository and in an interview."
    )
    t.append("")
    t.append(
        "If you are revising, read the **Strategy** and **State** rows first. Between them they "
        "cover most of what an LLD interview will ask you to reach for."
    )
    t.append("")

    ordered = sorted(by_pattern, key=lambda p: (-len(by_pattern[p]), p))
    for p in ordered:
        slugs = sorted(by_pattern[p], key=lambda s: title_of.get(s, s))
        t.append(f"## {p}")
        t.append("")
        if p in PATTERN_NOTES:
            t.append(PATTERN_NOTES[p])
            t.append("")
        for s in slugs:
            grp = group_of.get(s, "case-studies")
            t.append(f"- [{title_of.get(s, s)}]({'../' + grp}/{s}/)")
        t.append("")

    t.append("---")
    t.append("")
    t.append("## Patterns with no entry above")
    t.append("")
    t.append(
        "Command, Template Method, Facade, Composite, Bridge, Flyweight, Prototype, Iterator, "
        "Mediator, Memento and Visitor live in [the pattern catalogue](../concepts/patterns-catalog/) "
        "as compact standalone demos. They come up as follow-up questions rather than as the "
        "shape of a whole design, so they are not woven into the case studies."
    )
    t.append("")
    t.append(
        f"*All of these are taught as the fix to a problem you have actually hit in "
        f"[{COURSE_NAME}]({COURSE_URL}). The distributed-systems counterpart is "
        f"[{HLD_COURSE_NAME}]({HLD_COURSE_URL}).*"
    )
    t.append("")
    (ROOT / "docs" / "patterns-index.md").write_text("\n".join(t), encoding="utf-8")


def write_root_readme(cases: list[tuple], concepts: list[tuple]) -> None:
    total_files = len(list(ROOT.rglob("*.java")))
    t = []
    t.append("# Low-Level Design in Java")
    t.append("")
    t.append(
        "> 21 LLD interview systems and 9 language drills, in plain Java. Every folder compiles, "
        "every folder runs, and every folder prints something that argues for its design."
    )
    t.append("")
    t.append(
        "![Java](https://img.shields.io/badge/Java-21%2B-orange?logo=openjdk&logoColor=white) "
        "![Verified on JDK 25](https://img.shields.io/badge/verified%20on-JDK%2025-brightgreen) "
        "![No dependencies](https://img.shields.io/badge/dependencies-none-blue) "
        "![License: MIT](https://img.shields.io/badge/license-MIT-lightgrey)"
    )
    t.append("")
    t.append(
        f"**{total_files} Java files · {len(cases)} systems · {len(concepts)} drills · "
        "no build tool, no dependencies · verified on JDK 25**"
    )
    t.append("")
    t.append(
        f"Companion courses: **[{COURSE_NAME}]({COURSE_URL})** (low-level design — this repo) "
        f"and **[{HLD_COURSE_NAME}]({HLD_COURSE_URL})** (high-level / distributed system design)."
    )
    t.append("")
    t.append(
        "Most LLD repositories are class diagrams with the code left as an exercise, or code that "
        "has never been run. This one is the opposite: `javac` and `java` on any folder, and the "
        "demo walks you through the design decision it exists to make — including the version that "
        "gets it wrong, so you can see the difference."
    )
    t.append("")
    t.append("```bash")
    t.append("git clone https://github.com/AnandRochlani/low-level-design-java.git")
    t.append("cd low-level-design-java/case-studies/parking-lot")
    t.append("javac -d out $(find . -name '*.java') && java -cp out Main")
    t.append("```")
    t.append("")
    t.append("---")
    t.append("")
    t.append("## Start here")
    t.append("")
    t.append(
        "New to this, or short on time before an interview? Read these three, in this order — "
        "they cover the two abstractions that most LLD questions actually turn on."
    )
    t.append("")
    t.append(
        "1. **[Vending Machine](case-studies/vending-machine/)** — the smallest system where a "
        "state machine clearly beats a pile of booleans."
    )
    t.append(
        "2. **[Parking Lot](case-studies/parking-lot/)** — the one you are most likely to be "
        "asked, and two strategies swapped while it runs."
    )
    t.append(
        "3. **[docs/interview-framework.md](docs/interview-framework.md)** — the 45-minute clock "
        "and the six questions to open with."
    )
    t.append("")
    t.append("---")
    t.append("")
    t.append(f"## The {len(cases)} systems")
    t.append("")
    t.append("| System | What it is really about | Patterns | Types |")
    t.append("|---|---|---|---|")
    for slug, title, st, tag, n, _ in sorted(cases, key=lambda r: (-r[2], r[1])):
        pats = ", ".join(PATTERNS.get(slug, [])) or "—"
        t.append(f"| [{title}](case-studies/{slug}/) {stars(st)} | {tag} | {pats} | {n} |")
    t.append("")
    t.append(
        "Looking for one pattern in particular? "
        "[**Where each pattern actually appears**](docs/patterns-index.md)."
    )
    t.append("")
    t.append("## The 9 drills")
    t.append("")
    t.append(
        "Short, runnable programs for the language mechanics and principles that LLD interviews "
        "probe directly."
    )
    t.append("")
    t.append("| Drill | What it shows | Types |")
    t.append("|---|---|---|")
    for slug, title, st, tag, n, _ in sorted(concepts, key=lambda r: r[1]):
        t.append(f"| [{title}](concepts/{slug}/) | {tag} | {n} |")
    t.append("")
    t.append("---")
    t.append("")
    t.append("## How to use this for an interview")
    t.append("")
    t.append(
        "Reading a finished design teaches you much less than rebuilding it. For each system:"
    )
    t.append("")
    t.append("1. Read only **The problem** and **Deliberately out of scope** in its README.")
    t.append("2. Close it. Draw your own class diagram, on paper, in ten minutes.")
    t.append("3. Open the diagram in the README and diff it against yours.")
    t.append(
        "4. Read **Design decisions worth defending** — that section is the part an interviewer "
        "is actually grading."
    )
    t.append("5. Run the demo and read the output.")
    t.append("")
    t.append("There is a 45-minute walkthrough of the method in [docs/interview-framework.md](docs/interview-framework.md).")
    t.append("")
    t.append("## Requirements")
    t.append("")
    t.append(
        "A JDK, and nothing else. No Maven, no Gradle, no dependencies — every folder is plain "
        "`javac`-able source so you can read it without a build system in the way."
    )
    t.append("")
    t.append(
        "Verified on **JDK 25**. Everything compiles on **JDK 21** except `concepts/sealed-types`, "
        "which uses unnamed variables (`case Card _`) and needs **JDK 22+**."
    )
    t.append("")
    t.append(
        "Two folders — `concepts/oop-mechanics/broken/` and `concepts/sealed-types/broken/` — "
        "**do not compile on purpose**. Each file there is a specific compiler error worth being "
        "able to predict. They are excluded from every build command in this repo."
    )
    t.append("")
    t.append("## Regenerating the docs")
    t.append("")
    t.append(
        "Every README, class diagram and captured output in this repository is generated from the "
        "sources:"
    )
    t.append("")
    t.append("```bash")
    t.append("python3 tools/generate_docs.py")
    t.append("```")
    t.append("")
    t.append(
        "The diagrams are parsed out of the `.java` files and the terminal output is captured by "
        "actually running each demo, so neither can drift from the code."
    )
    t.append("")
    t.append("## The courses")
    t.append("")
    t.append(
        f"I teach this material in **[{COURSE_NAME}]({COURSE_URL})** — the four pillars, the five "
        "SOLID principles, eleven design patterns, and four of these systems (Parking Lot, Library, "
        "Elevator, Chess) built from a blank page on camera: requirements first, then the diagram, "
        "then the code, with the wrong version written first so the fix has something to fix."
    )
    t.append("")
    t.append(
        "This repository is deliberately larger than the course and stands entirely on its own — "
        "clone it, run it, and never buy anything. The course is for people who want the reasoning "
        "narrated rather than reconstructed from source. There are also free written walkthroughs "
        f"at [{SITE_URL.replace('https://', '')}]({SITE_URL})."
    )
    t.append("")
    t.append(
        f"LLD is one half of the design interview. The other half — scaling, storage, caching, "
        f"queues, consistency and the back-of-the-envelope numbers behind them — is "
        f"**[{HLD_COURSE_NAME}]({HLD_COURSE_URL})**. Take them together if you are preparing "
        f"end to end; either one stands on its own."
    )
    t.append("")
    t.append("## Licence")
    t.append("")
    t.append("MIT — see [LICENSE](LICENSE). Use it in your own prep, teaching or projects.")
    t.append("")
    (ROOT / "README.md").write_text("\n".join(t), encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
