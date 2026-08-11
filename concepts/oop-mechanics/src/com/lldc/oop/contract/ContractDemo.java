package com.lldc.oop.contract;

/**
 * Interface vs abstract class.
 *
 *   interface       -> a contract. Behaviour allowed (default/static/private),
 *                      state NOT allowed. Many per class. Can be a lambda.
 *   abstract class  -> a partially built thing. State, constructors, final
 *                      template methods, every access modifier. Exactly one.
 */
public final class ContractDemo {

    private ContractDemo() { }

    public static void run() {
        SmsChannel sms = new SmsChannel();

        System.out.println("== 1. the abstract class holds STATE ==");
        System.out.println("  " + sms.send("bay full"));
        System.out.println("  " + sms.send("bay free"));
        System.out.println("  sent counter lives in Channel -> " + sms.sent());

        System.out.println("== 2. the interface holds a CONTRACT plus shared behaviour ==");
        System.out.println("  sms.retryPlan()      -> " + sms.retryPlan());
        System.out.println("  sms.attempt(3)       -> " + sms.attempt(3));
        System.out.println("  sms.attempt(4)       -> " + sms.attempt(4));
        System.out.println("  Retryable.MAX_ATTEMPTS is public static final -> " + Retryable.MAX_ATTEMPTS);

        System.out.println("== 3. one superclass, many interfaces ==");
        System.out.println("  SmsChannel extends Channel   -> " + (sms instanceof Channel));
        System.out.println("  SmsChannel implements Retryable -> " + (sms instanceof Retryable));
        System.out.println("  SmsChannel implements Auditable -> " + (sms instanceof Auditable));
        System.out.println("  " + sms.auditLine());

        System.out.println("== 4. an interface with ONE abstract method can be a lambda ==");
        Retryable never = n -> false;
        System.out.println("  Retryable never = n -> false; never.attempt(1) -> " + never.attempt(1));
        System.out.println("  never.retryPlan() (inherited default)          -> " + never.retryPlan());
        System.out.println("  an abstract class can never be written that way.");

        System.out.println("== 5. the template method is final, so nobody can break the order ==");
        EmailChannel email = new EmailChannel();
        System.out.println("  " + email.send("bay full"));
    }
}

interface Retryable {
    /** Fields in an interface are implicitly public static final. */
    int MAX_ATTEMPTS = 3;

    /** The one abstract method. */
    boolean attempt(int attemptNumber);

    /** Behaviour with no state behind it. */
    default String retryPlan() {
        return backoff(MAX_ATTEMPTS);
    }

    /** private interface method (Java 9+) — a helper nobody outside can call. */
    private String backoff(int attempts) {
        return attempts + " attempts, doubling backoff";
    }

    /** static factory — lives on the interface, not on any implementation. */
    static Retryable never() {
        return attemptNumber -> false;
    }
}

interface Auditable {
    String auditLine();
}

abstract class Channel {
    /** State. An interface cannot declare this. */
    private final String name;
    private int sent;

    /** Constructor. An interface cannot declare this either. */
    protected Channel(String name) {
        this.name = name;
    }

    /** The hole every subclass must fill. */
    protected abstract String deliver(String message);

    /** Template method: final, so the sequence is not negotiable. */
    public final String send(String message) {
        sent++;
        return name + " #" + sent + " -> " + deliver(message);
    }

    public int sent() { return sent; }

    public String name() { return name; }
}

final class SmsChannel extends Channel implements Retryable, Auditable {

    SmsChannel() { super("sms"); }

    @Override
    protected String deliver(String message) { return message.toUpperCase(); }

    @Override
    public boolean attempt(int attemptNumber) { return attemptNumber <= MAX_ATTEMPTS; }

    @Override
    public String auditLine() { return "audit: " + name() + " sent " + sent(); }
}

final class EmailChannel extends Channel {

    EmailChannel() { super("email"); }

    @Override
    protected String deliver(String message) { return "<p>" + message + "</p>"; }
}
