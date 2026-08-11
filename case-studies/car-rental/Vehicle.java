import java.util.ArrayList;
import java.util.List;

/**
 * One physical car. Not a "kind of car" — a specific piece of metal with a plate,
 * which is standing in exactly one place at any moment (or nowhere, because it is out on rent).
 */
public final class Vehicle {

    private final String plate;
    private final VehicleClass vehicleClass;
    private final String model;
    private final List<String> log = new ArrayList<>();

    private VehicleStatus status = VehicleStatus.AVAILABLE;
    private String atBranch;   // null while the car is on the road

    public Vehicle(String plate, VehicleClass vehicleClass, String model, String homeBranch) {
        this.plate = plate;
        this.vehicleClass = vehicleClass;
        this.model = model;
        this.atBranch = homeBranch;
        log.add("registered at " + homeBranch);
    }

    public String plate() { return plate; }
    public VehicleClass vehicleClass() { return vehicleClass; }
    public String model() { return model; }
    public VehicleStatus status() { return status; }
    public String atBranch() { return atBranch; }
    public List<String> log() { return List.copyOf(log); }

    /** Package-private: only the Fleet moves a car. */
    void moveTo(String branchCode) { this.atBranch = branchCode; }

    /** Package-private: only the Fleet changes a car's status. */
    void setStatus(VehicleStatus next) { this.status = next; }

    void note(String event) { log.add(event); }

    @Override
    public String toString() { return model + "[" + plate + "]"; }
}

/** What the customer books, and what sets the base rate. */
enum VehicleClass {
    HATCHBACK("HAT", 220_000),
    SEDAN("SED", 320_000),
    SUV("SUV", 480_000),
    VAN("VAN", 600_000);

    private final String tag;
    private final long baseDailyPaise;

    VehicleClass(String tag, long baseDailyPaise) {
        this.tag = tag;
        this.baseDailyPaise = baseDailyPaise;
    }

    String tag() { return tag; }

    long baseDailyPaise() { return baseDailyPaise; }
}

/** Where the metal is in its life cycle. IN_SERVICE is the one the hotel never needs. */
enum VehicleStatus { AVAILABLE, ON_RENT, IN_SERVICE }
