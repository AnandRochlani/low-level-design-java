package com.lldc.oop.diamond;

/**
 * The five shapes of inheritance, and the one Java refuses.
 *
 *   single       Vehicle -> Bus
 *   multi-level  Vehicle -> Bus -> ElectricBus
 *   hierarchical Vehicle -> Bus, Vehicle -> Tram
 *   multiple     BANNED for classes (see broken/MultipleExtendsBroken.java)
 *   hybrid       one superclass + several interfaces
 *
 * Interfaces bring the diamond back for BEHAVIOUR, so the compiler forces
 * you to resolve it by hand.
 */
public final class DiamondDemo {

    private DiamondDemo() { }

    public static void run() {
        System.out.println("== 1. single: Bus extends Vehicle ==");
        System.out.println("  new Bus().move()          -> " + new Bus().move());

        System.out.println("== 2. multi-level: ElectricBus extends Bus extends Vehicle ==");
        ElectricBus eb = new ElectricBus();
        System.out.println("  eb.move()                 -> " + eb.move());
        System.out.println("  eb.wheels() nearest wins  -> " + eb.wheels()
                         + "   (Vehicle says 4, Bus says 6)");

        System.out.println("== 3. hierarchical: Bus and Tram share one parent ==");
        System.out.println("  new Tram().move()         -> " + new Tram().move());

        System.out.println("== 4. hybrid: one class + two interfaces ==");
        Receipt r = new Receipt("T-7741");
        System.out.println("  r instanceof Document     -> " + (r instanceof Document));
        System.out.println("  r instanceof Timestamped  -> " + (r instanceof Timestamped));
        System.out.println("  r instanceof Signed       -> " + (r instanceof Signed));

        System.out.println("== 5. the diamond: two defaults, same signature ==");
        System.out.println("  Timestamped.super.header()-> " + new Timestamped() { }.header());
        System.out.println("  Signed.super.header()     -> " + new Signed() { }.header());
        System.out.println("  Receipt.header()          -> " + r.header());
        System.out.println("  without that override this file does not compile.");
    }
}

class Vehicle {
    String move()  { return "a vehicle moves"; }
    int wheels()   { return 4; }
}

class Bus extends Vehicle {
    @Override String move() { return "a bus follows a route"; }
    @Override int wheels()  { return 6; }
}

class ElectricBus extends Bus {
    @Override String move() { return "an electric bus follows a route, silently"; }
}

class Tram extends Vehicle {
    @Override String move() { return "a tram follows rails"; }
}

interface Document {
    String body();
}

interface Timestamped {
    default String header() { return "[2026-08-03]"; }
}

interface Signed {
    default String header() { return "[signed A.R.]"; }
}

final class Receipt implements Document, Timestamped, Signed {

    private final String id;

    Receipt(String id) { this.id = id; }

    @Override
    public String body() { return "receipt " + id; }

    /** Mandatory. Java will not guess which default you meant. */
    @Override
    public String header() {
        return Timestamped.super.header() + " " + Signed.super.header();
    }
}
