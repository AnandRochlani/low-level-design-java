/**
 * The family root. CHECKED, because every one of these failures has a real
 * recovery the caller can perform, and SEALED so the compiler knows the whole
 * family — which lets a caller switch over it with no `default` branch.
 */
public abstract sealed class ParkingException extends Exception
        permits LotFullException, OversizeVehicleException {

    protected ParkingException(String message) {
        super(message);
    }
}
