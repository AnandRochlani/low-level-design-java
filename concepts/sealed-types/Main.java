import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        System.out.println("== 1. the closed set ==");
        for (Class<?> permitted : PaymentMethod.class.getPermittedSubclasses()) {
            System.out.println("  permits " + permitted.getSimpleName());
        }

        System.out.println("== 2. exhaustive switch, no default ==");
        List<PaymentMethod> methods = List.of(
                new Card("HDFC", "4412", 250000),
                new Card("ICICI", "9080", 250000),
                new Upi("anand@okaxis", 45000),
                new Cash(12000),
                new NetBanking("SBI", 900000));

        for (PaymentMethod m : methods) {
            System.out.printf("  %-24s paid %-10s fee %s%n",
                    Fees.describe(m),
                    Fees.rupees(m.amountPaise()),
                    Fees.rupees(Fees.feePaise(m)));
        }

        System.out.println("== 3. states as a sealed set ==");
        List<OrderState> life = List.of(
                new OrderState.Draft(),
                new OrderState.Placed("ORD-7781"),
                new OrderState.Shipped("ORD-7781", "BLR-991"),
                new OrderState.Delivered("ORD-7781", LocalDate.of(2026, 8, 1)),
                new OrderState.Cancelled("ORD-7782", "out of stock"));

        for (OrderState s : life) {
            System.out.printf("  %-11s %-44s refundable=%s%n",
                    s.getClass().getSimpleName(),
                    OrderState.banner(s),
                    OrderState.isRefundable(s));
        }
    }
}
