package com.lldc.oop.init;

/**
 * Object initialization order, and the trap that comes with it:
 * a constructor calling an overridable method runs the SUBCLASS version
 * before the subclass has initialized anything.
 */
public final class InitDemo {

    private InitDemo() { }

    public static void run() {
        System.out.println("== 1. first new BusTerminal() ==");
        BusTerminal first = new BusTerminal();
        System.out.println("  after construction: " + first.describeNow());

        System.out.println("== 2. second new BusTerminal(): static blocks do NOT run again ==");
        new BusTerminal();

        System.out.println("== 3. this(...) chaining: the other constructor runs first ==");
        new Ticket();

        System.out.println("== 4. can a final field be seen as null? ==");
        new Gate().report();
    }
}

/**
 * `final` promises ONE assignment, not "assigned before anybody looks".
 * The only field that survives the super() call is the compile-time constant,
 * because javac inlines the literal and never reads the field at all.
 */
class Gate extends Terminal {

    private final String literal  = "OPEN";                 // compile-time constant
    private final String computed = "OP".concat("EN");      // not a constant
    private final int    limit;                             // blank final

    Gate() {
        super();
        this.limit = 40;
    }

    @Override
    void describe() {
        log("      during super(): literal=" + literal
          + " computed=" + computed + " limit=" + limit);
    }

    void report() {
        log("      after  new Gate(): literal=" + literal
          + " computed=" + computed + " limit=" + limit);
    }
}

class Terminal {

    static final String KIND;

    static {
        KIND = "terminal";
        log("[1] static block   Terminal      (once, at class load)");
    }

    {
        log("[3] instance block Terminal");
    }

    Terminal() {
        log("[4] constructor    Terminal      body");
        describe();                       // <-- the trap
    }

    /** Overridable, and called from a constructor. */
    void describe() {
        log("      Terminal.describe()");
    }

    static void log(String s) {
        System.out.println("  " + s);
    }
}

class BusTerminal extends Terminal {

    private String label = "PUNE-CENTRAL";        // plain field
    private int bays = 12;                        // plain field
    private final String code = "PN";             // compile-time constant: inlined
    private final String probe = probe();         // proves when field init happens

    static {
        log("[2] static block   BusTerminal   (once, at class load)");
    }

    {
        log("[6] instance block BusTerminal");
    }

    private String probe() {
        log("[5] field init     BusTerminal   label=" + label + " bays=" + bays);
        return "ok";
    }

    BusTerminal() {
        super();                                   // implicit anyway
        log("[7] constructor    BusTerminal   body  " + describeNow());
    }

    @Override
    void describe() {
        log("      BusTerminal.describe() label=" + label
          + " bays=" + bays + " code=" + code);
    }

    String describeNow() {
        return "label=" + label + " bays=" + bays + " code=" + code;
    }
}

class Ticket {

    Ticket() {
        this("WALK-IN");
        Terminal.log("[b] Ticket()       body");
    }

    Ticket(String kind) {
        Terminal.log("[a] Ticket(String) body, kind=" + kind);
    }
}
