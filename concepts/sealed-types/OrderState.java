import java.time.LocalDate;

/** A closed set of states, exactly like VendingState in lesson 68. */
public sealed interface OrderState {

    record Draft()                                  implements OrderState {}
    record Placed(String orderId)                   implements OrderState {}
    record Shipped(String orderId, String tracking) implements OrderState {}
    record Delivered(String orderId, LocalDate on)  implements OrderState {}
    record Cancelled(String orderId, String reason) implements OrderState {}

    /** Data carried by the state, not looked up from a separate field. */
    static String banner(OrderState state) {
        return switch (state) {
            case Draft _                          -> "Cart is still open";
            case Placed(String id)                -> "Order " + id + " placed";
            case Shipped(String id, String track) -> "Order " + id + " shipped, track " + track;
            case Delivered(String id, var on)     -> "Order " + id + " delivered on " + on;
            case Cancelled(String id, String why) -> "Order " + id + " cancelled: " + why;
        };
    }

    static boolean isRefundable(OrderState state) {
        return switch (state) {
            case Placed _, Shipped _ -> true;
            case Draft _, Delivered _, Cancelled _ -> false;
        };
    }
}
