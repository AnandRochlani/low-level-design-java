public sealed interface PaymentMethod
        permits Card, Upi, Cash, NetBanking {

    int amountPaise();
}
