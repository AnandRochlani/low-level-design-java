import java.util.Set;

/**
 * Second member of the family: the lot works, it just does not accept this size.
 * A different failure, a different recovery, the same base type.
 */
public final class OversizeVehicleException extends ParkingException {

    private final String size;
    private final Set<String> permitted;

    public OversizeVehicleException(String size, Set<String> permitted) {
        super(size + " vehicles are not accepted here (this lot takes " + permitted + ")");
        this.size = size;
        this.permitted = Set.copyOf(permitted);
    }

    public String size() {
        return size;
    }

    public Set<String> permitted() {
        return permitted;
    }
}
