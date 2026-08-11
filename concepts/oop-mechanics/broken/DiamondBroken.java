// NOT part of the build. Compiled on its own to capture the real javac error.
//   javac -d /tmp/broken broken/DiamondBroken.java
package com.lldc.oop.broken;

interface Timestamped {
    default String header() { return "[2026-08-03]"; }
}

interface Signed {
    default String header() { return "[signed A.R.]"; }
}

/** No override. Java refuses to pick a winner. */
class Receipt implements Timestamped, Signed {
}
