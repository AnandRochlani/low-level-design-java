// NOT part of the build. Compiled on its own to capture the real javac error
// for lesson 10a.
package com.lldc.oop.broken;

abstract class Channel {
    abstract String deliver(String message);
}

class UseChannel {
    Object make() { return new Channel(); }
}
