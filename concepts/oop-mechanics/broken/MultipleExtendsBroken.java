// NOT part of the build. Compiled on its own to capture the real javac error.
package com.lldc.oop.broken;

class Timer {
    String header() { return "[2026-08-03]"; }
}

class Signer {
    String header() { return "[signed A.R.]"; }
}

/** Two superclasses. Java has never allowed this. */
class Slip extends Timer, Signer {
}
