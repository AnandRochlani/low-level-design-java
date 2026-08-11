package com.lldc.oop.access;

/** A stranger — but a stranger in the same package. */
public final class SamePackagePeek {

    private SamePackagePeek() { }

    public static String peek(Meter m) {
        // m.privateReading;  <-- would not compile, even here
        return "same package sees public=" + m.publicReading
             + " protected=" + m.protectedReading
             + " package=" + m.packageReading
             + " private=BLOCKED";
    }
}
