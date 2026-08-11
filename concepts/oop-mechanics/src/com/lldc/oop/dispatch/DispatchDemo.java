package com.lldc.oop.dispatch;

/**
 * Dynamic dispatch: instance methods are chosen at RUNTIME by the object.
 * Fields and static methods are chosen at COMPILE TIME by the reference.
 */
public final class DispatchDemo {

    private DispatchDemo() { }

    public static void run() {
        Notifier ref = new SmsNotifier();

        System.out.println("== 1. one object, one reference type ==");
        System.out.println("  declared type : Notifier");
        System.out.println("  actual object : " + ref.getClass().getSimpleName());

        System.out.println("== 2. instance method -> the OBJECT decides ==");
        System.out.println("  ref.send(\"delayed\")        -> " + ref.send("delayed"));

        System.out.println("== 3. field -> the REFERENCE decides ==");
        System.out.println("  ref.channel                -> " + ref.channel);
        System.out.println("  ((SmsNotifier) ref).channel-> " + ((SmsNotifier) ref).channel);

        System.out.println("== 4. static method -> the REFERENCE decides ==");
        System.out.println("  Notifier.tag()             -> " + Notifier.tag());
        System.out.println("  SmsNotifier.tag()          -> " + SmsNotifier.tag());

        System.out.println("== 5. both rules firing in one line ==");
        System.out.println("  ref.audit(\"delayed\")       -> " + ref.audit("delayed"));
    }
}

class Notifier {
    String channel = "generic";

    static String tag() { return "Notifier.tag()"; }

    String send(String msg) { return "Notifier.send(" + msg + ")"; }

    /** Not overridable. Reads the field HERE, calls the method THERE. */
    final String audit(String msg) {
        return "audit[channel=" + channel + "] " + send(msg);
    }
}

class SmsNotifier extends Notifier {
    String channel = "sms";

    static String tag() { return "SmsNotifier.tag()"; }

    @Override
    String send(String msg) { return "SmsNotifier.send(" + msg.toUpperCase() + ")"; }
}
