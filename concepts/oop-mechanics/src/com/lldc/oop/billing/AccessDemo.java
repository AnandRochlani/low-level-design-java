package com.lldc.oop.billing;

import com.lldc.oop.access.Meter;
import com.lldc.oop.access.SamePackagePeek;

public final class AccessDemo {

    private AccessDemo() { }

    public static void run() {
        Meter m = new Meter();

        System.out.println("== 1. from inside the class ==");
        System.out.println("  " + m.selfCheck());

        System.out.println("== 2. from another class in the SAME package ==");
        System.out.println("  " + SamePackagePeek.peek(m));

        System.out.println("== 3. from an unrelated class in ANOTHER package ==");
        System.out.println("  outsider sees public=" + m.publicReading + " and " + m.publicPing());
        System.out.println("  protected/package/private are all BLOCKED here");

        System.out.println("== 4. from a SUBCLASS in another package ==");
        SmartMeter sm = new SmartMeter();
        System.out.println("  " + sm.throughInheritance());
        System.out.println("  " + sm.throughAnotherReference(m));
    }
}
