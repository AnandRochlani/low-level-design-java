import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

/** Search, reserve, hand over, take back. Four verbs, and the last one is the interesting one. */
public final class RentalService {

    /** A started late day costs one and a half normal days. */
    private static final long LATE_MULTIPLIER_NUM = 3;
    private static final long LATE_MULTIPLIER_DEN = 2;

    private static final long DAMAGE_FEE_PAISE = 800_000;
    private static final int  FUEL_EXPECTED_PERCENT = 90;
    private static final long REFUEL_PAISE_PER_PERCENT = 8_000;

    private final Fleet fleet;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();

    private RateStrategy rate = RateStrategy.daily();
    private int seq = 0;

    public RentalService(Fleet fleet) { this.fleet = fleet; }

    public void useRate(RateStrategy next) {
        this.rate = next;
        System.out.println("  rate rule switched to \"" + next.name() + "\"");
    }

    public String rateName() { return rate.name(); }

    /** Available means: standing HERE, roadworthy, and not already claimed for these dates. */
    public List<Vehicle> search(String branchCode, VehicleClass vehicleClass, DateRange window) {
        List<Vehicle> free = new ArrayList<>();
        for (Vehicle vehicle : fleet.at(branchCode, vehicleClass)) {
            if (vehicle.status() != VehicleStatus.AVAILABLE) continue;
            if (claimed(vehicle, window)) continue;
            free.add(vehicle);
        }
        return free;
    }

    private boolean claimed(Vehicle vehicle, DateRange window) {
        for (Reservation r : reservations.values()) {
            if (r.holdsMetal() && r.vehicle() == vehicle && r.window().overlaps(window)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The add-ons arrive as a LIST, not a set — because they are stacked as decorators,
     * and one of them is priced off the running subtotal.
     */
    public Optional<Reservation> reserve(String customer,
                                         String pickupBranch,
                                         String dropoffBranch,
                                         VehicleClass vehicleClass,
                                         DateRange window,
                                         List<AddOn> addOns) {

        OptionalLong relocation = fleet.relocationFeePaise(pickupBranch, dropoffBranch);
        if (relocation.isEmpty()) {
            System.out.println("  ! REFUSED  one-way " + pickupBranch + " -> " + dropoffBranch
                    + " is outside the drop network");
            return Optional.empty();
        }

        List<Vehicle> free = search(pickupBranch, vehicleClass, window);
        if (free.isEmpty()) {
            System.out.println("  ! NO STOCK  no " + vehicleClass + " at " + pickupBranch + " for " + window
                    + "  (" + fleet.countInFleet(vehicleClass) + " in the fleet, none of them here)");
            return Optional.empty();
        }

        Vehicle vehicle = free.get(0);

        Charge charge = new BaseRental(rate, vehicleClass, window);
        for (AddOn addOn : addOns) {
            charge = AddOnCharge.wrap(charge, addOn, window.days());
        }

        List<String> lines = new ArrayList<>(charge.lines());
        long total = charge.amountPaise();
        if (relocation.getAsLong() > 0) {
            lines.add(Charge.line("+ one-way relocation", relocation.getAsLong()));
            total += relocation.getAsLong();
        }

        String id = String.format("R-%03d", ++seq);
        Reservation reservation = new Reservation(id, customer, vehicle,
                pickupBranch, dropoffBranch, window, addOns, total, lines);
        reservations.put(id, reservation);
        vehicle.note("reserved by " + customer + " " + window);

        System.out.println("  " + id + "  " + customer + "  " + vehicle + "  "
                + pickupBranch + " -> " + dropoffBranch + "  " + window);
        lines.forEach(System.out::println);
        System.out.println(Charge.line("= quoted at booking", total));
        return Optional.of(reservation);
    }

    public void pickUp(String reservationId) {
        Reservation reservation = require(reservationId);
        fleet.checkOut(reservation.vehicle());
        reservation.markPickedUp();
        System.out.println("  " + reservationId + "  " + reservation.vehicle() + " leaves "
                + reservation.pickupBranch() + "  due " + reservation.window().end()
                + " at " + reservation.dropoffBranch());
    }

    /**
     * The return leg. This is the half of the problem a hotel does not have: the asset
     * comes back, somewhere, in some condition, and both of those cost money.
     */
    public long returnVehicle(String reservationId, ReturnInspection inspection) {
        Reservation reservation = require(reservationId);
        Vehicle vehicle = reservation.vehicle();

        List<String> lines = new ArrayList<>();
        long extra = 0;

        long lateDays = ChronoUnit.DAYS.between(reservation.window().end(), inspection.on());
        if (lateDays > 0) {
            long fee = lateDays * vehicle.vehicleClass().baseDailyPaise()
                    * LATE_MULTIPLIER_NUM / LATE_MULTIPLIER_DEN;
            lines.add(Charge.line("late return x " + lateDays + "d @1.5x", fee));
            extra += fee;
        }

        int shortfall = FUEL_EXPECTED_PERCENT - inspection.fuelPercent();
        if (shortfall > 0) {
            long fee = shortfall * REFUEL_PAISE_PER_PERCENT;
            lines.add(Charge.line("refuel " + shortfall + "% short", fee));
            extra += fee;
        }

        VehicleStatus landsAs = VehicleStatus.AVAILABLE;
        if (inspection.damaged()) {
            landsAs = VehicleStatus.IN_SERVICE;
            if (reservation.covers(AddOn.DAMAGE_WAIVER)) {
                lines.add(Charge.line("damage (waiver applies)", 0));
            } else {
                lines.add(Charge.line("damage: " + inspection.damageNote(), DAMAGE_FEE_PAISE));
                extra += DAMAGE_FEE_PAISE;
            }
            vehicle.note("damage on return: " + inspection.damageNote());
        }

        fleet.checkIn(vehicle, inspection.branchCode(), landsAs);
        reservation.close(inspection.on(), extra);

        System.out.println("  " + reservationId + "  " + vehicle + " back at " + inspection.branchCode()
                + " on " + inspection.on() + "  fuel " + inspection.fuelPercent() + "%"
                + "  vehicle now " + vehicle.status());
        if (lines.isEmpty()) {
            System.out.println(Charge.line("nothing to settle", 0));
        } else {
            lines.forEach(System.out::println);
        }
        System.out.println(Charge.line("= due at return", extra));
        System.out.println(Charge.line("= rental total", reservation.quotedPaise() + extra));
        return extra;
    }

    public Optional<Reservation> byId(String id) { return Optional.ofNullable(reservations.get(id)); }

    private Reservation require(String id) {
        Reservation r = reservations.get(id);
        if (r == null) throw new IllegalArgumentException("no such reservation: " + id);
        return r;
    }
}

/** What the agent writes down while walking around the car. */
record ReturnInspection(String branchCode, LocalDate on, int fuelPercent, boolean damaged, String damageNote) {

    static ReturnInspection clean(String branchCode, LocalDate on) {
        return new ReturnInspection(branchCode, on, 100, false, "");
    }
}
