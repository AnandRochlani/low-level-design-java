import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;

/**
 * The metal, and where it is standing. Inventory is PER BRANCH, deliberately:
 * "we have two SUVs" is not an answer to "can I have an SUV in Mumbai on Tuesday".
 */
public final class Fleet {

    /** A one-way drop inside the same region costs this much to unwind. */
    public static final long RELOCATION_FEE_PAISE = 250_000;

    private final Map<String, Branch> branches = new LinkedHashMap<>();
    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();

    public void addBranch(String code, String city, String region) {
        branches.put(code, new Branch(code, city, region));
    }

    public void addVehicle(Vehicle vehicle) {
        Branch home = require(vehicle.atBranch());
        home.receive(vehicle.plate());
        vehicles.put(vehicle.plate(), vehicle);
    }

    /** Every car of this class physically standing at this branch right now. */
    public List<Vehicle> at(String branchCode, VehicleClass vehicleClass) {
        List<Vehicle> found = new ArrayList<>();
        for (String plate : require(branchCode).plates()) {
            Vehicle v = vehicles.get(plate);
            if (v.vehicleClass() == vehicleClass) {
                found.add(v);
            }
        }
        return found;
    }

    /**
     * Empty means "we will not take that drop-off". A value means "we will, for this fee".
     * The whole one-way policy is this one method.
     */
    public OptionalLong relocationFeePaise(String pickupBranch, String dropoffBranch) {
        Branch from = require(pickupBranch);
        Branch to = require(dropoffBranch);
        if (from.code().equals(to.code())) {
            return OptionalLong.of(0);
        }
        if (from.region().equals(to.region())) {
            return OptionalLong.of(RELOCATION_FEE_PAISE);
        }
        return OptionalLong.empty();
    }

    /** The car leaves the branch. It is now standing nowhere. */
    void checkOut(Vehicle vehicle) {
        require(vehicle.atBranch()).release(vehicle.plate());
        vehicle.moveTo(null);
        vehicle.setStatus(VehicleStatus.ON_RENT);
        vehicle.note("out on rent");
    }

    /** The car arrives somewhere — possibly not where it started. */
    void checkIn(Vehicle vehicle, String branchCode, VehicleStatus status) {
        require(branchCode).receive(vehicle.plate());
        vehicle.moveTo(branchCode);
        vehicle.setStatus(status);
        vehicle.note("returned to " + branchCode + " as " + status);
    }

    public int countInFleet(VehicleClass vehicleClass) {
        int n = 0;
        for (Vehicle v : vehicles.values()) {
            if (v.vehicleClass() == vehicleClass) n++;
        }
        return n;
    }

    public String positionLine(String branchCode) {
        Branch b = require(branchCode);
        Map<VehicleClass, Integer> counts = new LinkedHashMap<>();
        for (VehicleClass c : VehicleClass.values()) counts.put(c, 0);
        int offRoad = 0;
        for (String plate : b.plates()) {
            Vehicle v = vehicles.get(plate);
            counts.merge(v.vehicleClass(), 1, Integer::sum);
            if (v.status() == VehicleStatus.IN_SERVICE) offRoad++;
        }
        StringBuilder sb = new StringBuilder(String.format("%-8s %-11s", b.code(), b.city()));
        for (VehicleClass c : VehicleClass.values()) {
            sb.append(String.format(" %s %d", c.tag(), counts.get(c)));
        }
        sb.append("   on-site ").append(b.plates().size());
        if (offRoad > 0) sb.append("  (").append(offRoad).append(" in service)");
        return sb.toString();
    }

    public List<String> branchCodes() { return List.copyOf(branches.keySet()); }

    private Branch require(String code) {
        Branch b = branches.get(code);
        if (b == null) throw new IllegalArgumentException("no such branch: " + code);
        return b;
    }
}

/** A rental counter with a car park attached. It owns its own stock. */
final class Branch {

    private final String code;
    private final String city;
    private final String region;
    private final Set<String> plates = new LinkedHashSet<>();

    Branch(String code, String city, String region) {
        this.code = code;
        this.city = city;
        this.region = region;
    }

    String code() { return code; }
    String city() { return city; }
    String region() { return region; }
    /** Unmodifiable VIEW, not {@code Set.copyOf} — copyOf randomises iteration order per JVM run. */
    Set<String> plates() { return Collections.unmodifiableSet(plates); }

    void receive(String plate) { plates.add(plate); }

    void release(String plate) {
        if (!plates.remove(plate)) {
            throw new IllegalStateException(plate + " is not standing at " + code);
        }
    }
}
