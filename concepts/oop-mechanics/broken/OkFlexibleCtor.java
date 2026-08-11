// NOT part of the build. Proves JDK 25 accepts a statement BEFORE super()
// as long as it does not touch the instance (JEP 513).
package com.lldc.oop.broken;

class Station {
    private final String name;
    Station(String name) { this.name = name; }
}

class TramStation extends Station {
    TramStation() {
        System.out.println("validating before super()");
        super("tram");
    }
}
