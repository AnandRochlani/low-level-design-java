/** Same gate, honest failure: the caller acts on the exception's data. */
public class StrictGate {

    public static void admit(ParkingLot lot, Vehicle vehicle) {
        try {
            Ticket ticket = lot.park(vehicle);
            System.out.println("  BOOM barrier up | " + ticket + " | charged Rs.50");
        } catch (ParkingException e) {
            // Exhaustive over a sealed family: no `default`, and adding a third
            // exception makes this switch stop compiling until you handle it.
            String recovery = switch (e) {
                case LotFullException full ->
                        "redirect to overflow lot (" + full.size()
                                + " full at capacity " + full.capacity() + ")";
                case OversizeVehicleException big ->
                        "redirect to a " + big.size() + " lot";
            };
            System.out.println("  barrier stays DOWN | " + e.getMessage()
                    + " | recovery: " + recovery + " | charged Rs.0");
        }
    }
}
