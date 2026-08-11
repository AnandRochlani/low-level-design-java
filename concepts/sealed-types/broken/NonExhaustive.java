/**
 * Deliberately broken. Compile it on its own to see the compiler catch the
 * missing case:
 *
 *   javac -cp . broken/NonExhaustive.java
 */
public final class NonExhaustive {

    static int feePaise(PaymentMethod method) {
        return switch (method) {
            case Card _       -> 200;
            case Upi _        -> 0;
            case Cash _       -> 0;
            // NetBanking forgotten on purpose
        };
    }
}
