// NOT part of the build. Compiled on its own to capture the real javac errors
// for lesson 10a: an interface cannot hold instance state.
//   javac -d /tmp/broken broken/InterfaceStateBroken.java
package com.lldc.oop.broken;

interface Retryable {
    private int sent = 0;             // an interface field is public static final
    default void bump() { sent++; }   // so nothing can ever assign it
}
