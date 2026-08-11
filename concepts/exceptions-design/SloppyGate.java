/** The empty catch block. Everything downstream now runs on a lie. */
public class SloppyGate {

    public static void admit(ParkingLot lot, Vehicle vehicle) {
        try {
            lot.park(vehicle);
        } catch (ParkingException e) {
            // TODO: handle later
        }
        System.out.println("  BOOM barrier up | " + vehicle + " | charged Rs.50");
    }
}
