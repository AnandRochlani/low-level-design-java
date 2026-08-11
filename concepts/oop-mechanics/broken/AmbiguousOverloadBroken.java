// NOT part of the build. Compiled on its own to capture the real javac error
// for lesson 12a: in phases 1 and 2 a varargs method is treated as its array
// form, so Integer and int[] tie and neither is more specific.
package com.lldc.oop.broken;

class Fares {
    static String fare(Integer p) { return "fare(Integer)"; }
    static String fare(int... p)  { return "fare(int...)"; }

    static String pick() {
        return fare(null);
    }
}
