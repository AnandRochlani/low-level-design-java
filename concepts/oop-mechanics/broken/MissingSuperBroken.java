// NOT part of the build. Compiled on its own to capture the real javac error
// for lesson 11b: the implicit super() has nothing to call.
package com.lldc.oop.broken;

class Depot {
    private final String name;
    Depot(String name) { this.name = name; }
}

class BusDepot extends Depot {
    BusDepot() {
        System.out.println("built");
    }
}
