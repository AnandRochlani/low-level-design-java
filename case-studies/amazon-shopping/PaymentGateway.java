/**
 * The payment gateway is an INTERFACE because it is not our code and not our
 * problem. Card, UPI, net banking, cash on delivery — all of it is one seam,
 * and the order lifecycle never learns which one was used.
 */
public interface PaymentGateway {

    record Result(boolean approved, String reference) {
    }

    String name();

    Result charge(String orderId, int amountInPaise);

    Result refund(String orderId, int amountInPaise);
}

/** Deterministic stand-in: approves everything, numbers its transactions. */
final class CardGateway implements PaymentGateway {

    private int sequence = 0;

    @Override
    public String name() {
        return "card";
    }

    @Override
    public Result charge(String orderId, int amountInPaise) {
        return new Result(true, "TXN-" + (++sequence));
    }

    @Override
    public Result refund(String orderId, int amountInPaise) {
        return new Result(true, "RFD-" + (++sequence));
    }
}
