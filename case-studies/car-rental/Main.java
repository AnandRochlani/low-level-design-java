import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        Fleet fleet = new Fleet();
        fleet.addBranch("BLR-AP", "Bengaluru", "SOUTH");
        fleet.addBranch("BLR-CT", "Bengaluru", "SOUTH");
        fleet.addBranch("MUM-AP", "Mumbai", "WEST");

        fleet.addVehicle(new Vehicle("KA01-AA-1111", VehicleClass.SUV, "Ridgeline", "BLR-AP"));
        fleet.addVehicle(new Vehicle("KA01-AA-2222", VehicleClass.SUV, "Ridgeline", "BLR-AP"));
        fleet.addVehicle(new Vehicle("KA01-BB-3333", VehicleClass.SEDAN, "Meridian", "BLR-AP"));
        fleet.addVehicle(new Vehicle("KA05-CC-4444", VehicleClass.HATCHBACK, "Pebble", "BLR-CT"));
        fleet.addVehicle(new Vehicle("MH02-DD-5555", VehicleClass.SEDAN, "Meridian", "MUM-AP"));
        fleet.addVehicle(new Vehicle("MH02-EE-6666", VehicleClass.HATCHBACK, "Pebble", "MUM-AP"));

        RentalService rental = new RentalService(fleet);
        System.out.println("Kaveri Car Rental | rate=" + rental.rateName()
                + " | branches BLR-AP, BLR-CT (SOUTH) · MUM-AP (WEST)");

        DateRange sep = new DateRange(LocalDate.of(2026, 9, 12), LocalDate.of(2026, 9, 15));

        System.out.println("== 1. search: SUV at BLR-AP, " + sep + " ==");
        for (Vehicle v : rental.search("BLR-AP", VehicleClass.SUV, sep)) {
            System.out.println("  free: " + v + " standing at " + v.atBranch());
        }

        System.out.println("== 2. a normal rental, with add-ons ==");
        Optional<Reservation> booked = rental.reserve("Nikhil", "BLR-AP", "BLR-AP",
                VehicleClass.SUV, sep,
                List.of(AddOn.DAMAGE_WAIVER, AddOn.CHILD_SEAT, AddOn.GPS));

        System.out.println("== 3. same class, same dates, wrong city ==");
        rental.reserve("Farida", "MUM-AP", "MUM-AP", VehicleClass.SUV, sep, List.of());

        System.out.println("== 4. pick up, then bring it back two days late ==");
        rental.pickUp(booked.orElseThrow().id());
        rental.returnVehicle(booked.orElseThrow().id(),
                new ReturnInspection("BLR-AP", LocalDate.of(2026, 9, 17), 70, false, ""));

        System.out.println("== 5. a second rental that comes back damaged ==");
        DateRange oct = new DateRange(LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 5));
        Optional<Reservation> second = rental.reserve("Ipsita", "BLR-AP", "BLR-AP",
                VehicleClass.SEDAN, oct, List.of(AddOn.ADDITIONAL_DRIVER));
        rental.pickUp(second.orElseThrow().id());
        rental.returnVehicle(second.orElseThrow().id(),
                new ReturnInspection("BLR-AP", LocalDate.of(2026, 10, 5), 95, true, "rear bumper cracked"));
        System.out.println("  SEDANs bookable at BLR-AP next week: "
                + rental.search("BLR-AP", VehicleClass.SEDAN,
                        new DateRange(LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 14))).size()
                + "  (it is back on site, and still not rentable)");

        System.out.println("== 6. one-way BLR-AP -> BLR-CT: accepted, with a relocation fee ==");
        DateRange nov = new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 3));
        Optional<Reservation> oneWay = rental.reserve("Rehan", "BLR-AP", "BLR-CT",
                VehicleClass.SUV, nov, List.of(AddOn.GPS));

        System.out.println("== 7. one-way BLR-AP -> MUM-AP: refused ==");
        rental.reserve("Rehan", "BLR-AP", "MUM-AP", VehicleClass.SUV, nov, List.of(AddOn.GPS));

        System.out.println("== 8. the one-way completes: inventory moved ==");
        rental.pickUp(oneWay.orElseThrow().id());
        rental.returnVehicle(oneWay.orElseThrow().id(),
                ReturnInspection.clean("BLR-CT", LocalDate.of(2026, 11, 3)));
        for (String code : fleet.branchCodes()) {
            System.out.println("  " + fleet.positionLine(code));
        }

        System.out.println("== 9. the same three add-ons, stacked in the other order ==");
        DateRange dec = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        long waiverFirst = quoteOnly(VehicleClass.SUV, dec,
                List.of(AddOn.DAMAGE_WAIVER, AddOn.CHILD_SEAT, AddOn.GPS));
        long waiverLast = quoteOnly(VehicleClass.SUV, dec,
                List.of(AddOn.CHILD_SEAT, AddOn.GPS, AddOn.DAMAGE_WAIVER));
        System.out.println("  waiver innermost : " + Charge.rupees(waiverFirst));
        System.out.println("  waiver outermost : " + Charge.rupees(waiverLast));
        System.out.println("  difference       : " + Charge.rupees(waiverLast - waiverFirst));

        System.out.println("== 10. same booking, weekly rate rule ==");
        DateRange tenDays = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 11));
        System.out.println("  daily  : " + Charge.rupees(
                RateStrategy.daily().baseChargePaise(VehicleClass.SUV, tenDays)));
        rental.useRate(RateStrategy.weekly());
        rental.reserve("Meera", "BLR-AP", "BLR-AP", VehicleClass.SUV, tenDays, List.of());

        System.out.println("== 11. the vehicle log for the damaged car ==");
        for (String event : fleet.at("BLR-AP", VehicleClass.SEDAN).get(0).log()) {
            System.out.println("  - " + event);
        }
    }

    /** Builds a decorator stack and reads the total off it, without touching the fleet. */
    private static long quoteOnly(VehicleClass vehicleClass, DateRange window, List<AddOn> addOns) {
        Charge charge = new BaseRental(RateStrategy.daily(), vehicleClass, window);
        for (AddOn addOn : addOns) {
            charge = AddOnCharge.wrap(charge, addOn, window.days());
        }
        return charge.amountPaise();
    }
}
