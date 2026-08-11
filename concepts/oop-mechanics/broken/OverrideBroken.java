// NOT part of the build. Compiled on its own to capture the real javac errors
// for lesson 12a (what is NOT an override).
package com.lldc.oop.broken;

class Notifier {
    static String tag() { return "Notifier.tag()"; }
    public String send(String msg) { return "Notifier.send"; }
    final String audit(String msg) { return "audit"; }
}

class SmsNotifier extends Notifier {

    @Override                                   // error: static methods are hidden, not overridden
    static String tag() { return "SmsNotifier.tag()"; }

    @Override                                   // error: cannot reduce visibility
    private String send(String msg) { return "SmsNotifier.send"; }

    @Override                                   // error: cannot override a final method
    String audit(String msg) { return "nope"; }
}
