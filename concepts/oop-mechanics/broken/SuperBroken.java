// NOT part of the build. Compiled on its own to capture the real javac error
// for lesson 11b: JDK 25 allows statements before super() (JEP 513 flexible
// constructor bodies), but they may not touch the instance.
package com.lldc.oop.broken;

class Terminal {
    private final String name;
    Terminal(String name) { this.name = name; }
    String name() { return name; }
}

class BadTerminal extends Terminal {
    private int bays = 12;

    BadTerminal() {
        System.out.println(bays);   // error: cannot reference before super()
        super("bad");
    }
}
