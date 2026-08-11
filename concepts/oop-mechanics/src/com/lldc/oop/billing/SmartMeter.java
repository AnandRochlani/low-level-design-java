package com.lldc.oop.billing;

import com.lldc.oop.access.Meter;

/**
 * A subclass in a DIFFERENT package. This is where `protected` gets its real,
 * often-missed rule: you inherit it, you do not get to read it off other
 * instances.
 */
public class SmartMeter extends Meter {

    public String throughInheritance() {
        return "subclass, other package, via this: public=" + this.publicReading
             + " protected=" + this.protectedReading;
    }

    public String throughAnotherReference(Meter other) {
        // return "" + other.protectedReading;   <-- DOES NOT COMPILE
        return "subclass, other package, via another Meter reference: public="
             + other.publicReading + " protected=BLOCKED";
    }
}
