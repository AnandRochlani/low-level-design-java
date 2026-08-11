// NOT part of the build. Compiled on its own (with src on the classpath) to
// capture the real javac errors for lesson 9a.
//   javac -cp out -d /tmp/broken broken/AccessBroken.java
package com.lldc.oop.broken;

import com.lldc.oop.access.Meter;

class Outsider {
    String tryAll(Meter m) {
        return "" + m.publicReading      // fine
                  + m.protectedReading   // error: not a subclass, not same package
                  + m.packageReading     // error: different package
                  + m.privateReading;    // error: private
    }
}

class Child extends Meter {
    String throughOther(Meter other) {
        return "" + this.protectedReading    // fine: inherited, through this
                  + other.protectedReading;  // error: protected, other reference
    }
}
