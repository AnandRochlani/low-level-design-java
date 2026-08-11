public final class Fees {

    /** Exhaustive switch: no default branch anywhere. */
    public static int feePaise(PaymentMethod method) {
        return switch (method) {
            case Card(String bank, _, _) when bank.equals("HDFC") -> 0;
            case Card(_, _, int amount)                           -> Math.max(200, amount / 100);
            case Upi _                                            -> 0;
            case Cash _                                           -> 0;
            case NetBanking _                                     -> 500;
        };
    }

    public static String describe(PaymentMethod method) {
        return switch (method) {
            case Card(String bank, String last4, _) -> bank + " card ****" + last4;
            case Upi(String vpa, _)                 -> "UPI " + vpa;
            case Cash _                             -> "cash";
            case NetBanking(String bank, _)         -> bank + " net banking";
        };
    }

    public static String rupees(int paise) {
        return "Rs." + (paise / 100) + "." + String.format("%02d", paise % 100);
    }

    private Fees() {
    }
}
