/** Who is allowed to push an order from one state to the next. */
public enum Trigger {
    CUSTOMER,
    GATEWAY,
    WAREHOUSE,
    COURIER,
    SYSTEM
}
