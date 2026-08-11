import java.util.List;
import java.util.Optional;

/**
 * Narrated demo: a match, a trip state machine run to completion, a surge
 * trip, a cancellation after match, a request nobody can serve, an illegal
 * transition, and a matching-policy swap.
 */
public class Main {

    public static void main(String[] args) {
        Location indiranagar = new Location("Indiranagar", 0, 0);
        Location koramangala = new Location("Koramangala", 3000, 4000);
        Location hsr = new Location("HSR-Layout", 4000, 7000);
        Location whitefield = new Location("Whitefield", 12000, 5000);
        Location airport = new Location("Airport", 2000, 26000);

        RideService service = new RideService(new NearestDriverMatcher(6000), new StandardFare());
        service.register(new Driver("d1", "Farhan", VehicleType.MINI,
                new Location("Farhan-start", 500, 500), 430));
        service.register(new Driver("d2", "Ganesh", VehicleType.MINI,
                new Location("Ganesh-start", 2200, 1400), 490));
        service.register(new Driver("d3", "Hema", VehicleType.SEDAN,
                new Location("Hema-start", 1000, 200), 480));
        service.register(new Driver("d4", "Imran", VehicleType.AUTO,
                new Location("Imran-start", 200, 900), 420));
        service.register(new Driver("d5", "Jyoti", VehicleType.MINI,
                new Location("Jyoti-start", 11000, 5000), 500));
        service.register(new Driver("d6", "Kavya", VehicleType.MINI,
                new Location("Kavya-start", 1500, 900), 450));
        service.register(new Driver("d7", "Lokesh", VehicleType.MINI,
                new Location("Lokesh-start", 2600, 1000), 495));

        Rider priya = new Rider("r1", "Priya");
        Rider rahul = new Rider("r2", "Rahul");
        Rider sneha = new Rider("r3", "Sneha");
        Rider tarun = new Rider("r4", "Tarun");
        Rider umesh = new Rider("r5", "Umesh");

        System.out.println("=== RideShare | matching=" + service.matcher().name()
                + " | pricing=standard ===");
        printDrivers(service, indiranagar);
        System.out.println();

        System.out.println("== 1. Priya requests a MINI: the matcher picks ==");
        Trip t1 = service.requestRide(priya, indiranagar, koramangala, VehicleType.MINI)
                .orElseThrow();
        System.out.println();

        System.out.println("== 2. the trip state machine runs to completion ==");
        service.startTrip(t1);
        service.completeTrip(t1, 18);
        System.out.println("    final state: " + t1.state()
                + "  terminal? " + t1.state().isTerminal());
        System.out.println();

        System.out.println("== 3. surge: same code path, 1.80x multiplier ==");
        FareStrategy standard = new StandardFare();
        service.useFare(new SurgeFare(standard, 18000));
        Trip t2 = service.requestRide(rahul, indiranagar, hsr, VehicleType.MINI).orElseThrow();
        service.startTrip(t2);
        int surged = service.completeTrip(t2, 26);
        int unsurged = standard.fareInPaise(VehicleType.MINI, t2.distanceMetres(), 26);
        System.out.println("    without surge it would have been " + Money.format(unsurged)
                + "  (+" + Money.format(surged - unsurged) + ")");
        service.useFare(standard);
        System.out.println();

        System.out.println("== 4. Sneha cancels after the match ==");
        Trip t3 = service.requestRide(sneha, indiranagar, hsr, VehicleType.AUTO).orElseThrow();
        service.cancelTrip(t3, "rider changed plans");
        System.out.println();

        System.out.println("== 5. nobody can serve this request ==");
        Optional<Trip> t4 = service.requestRide(tarun, whitefield, airport, VehicleType.SEDAN);
        System.out.println("    trip created? " + t4.isPresent());
        System.out.println();

        System.out.println("== 6. illegal transition: start a cancelled trip ==");
        try {
            service.startTrip(t3);
            System.out.println("    !! we should never get here");
        } catch (IllegalStateException e) {
            System.out.println("    IllegalStateException: " + e.getMessage());
        }
        System.out.println();

        System.out.println("== 7. same request, different matching rule ==");
        List<Driver> pool = service.drivers();
        DriverMatcher nearest = new NearestDriverMatcher(6000);
        DriverMatcher topRated = new TopRatedMatcher(3000);
        System.out.println("    " + Money.pad(nearest.name(), 26) + "would pick: "
                + nearest.match(indiranagar, VehicleType.MINI, pool).orElseThrow());
        System.out.println("    " + Money.pad(topRated.name(), 26) + "would pick: "
                + topRated.match(indiranagar, VehicleType.MINI, pool).orElseThrow());
        service.useMatcher(topRated);
        Trip t5 = service.requestRide(umesh, indiranagar, koramangala, VehicleType.MINI)
                .orElseThrow();
        service.startTrip(t5);
        service.completeTrip(t5, 15);
        System.out.println();

        System.out.println("== 8. the board ==");
        printDrivers(service, indiranagar);
        for (Trip trip : service.trips()) {
            System.out.println("  " + Money.pad(trip.id(), 7)
                    + Money.pad(trip.rider().name(), 8)
                    + Money.pad(trip.state().toString(), 12)
                    + (trip.fareInPaise() > 0 ? Money.format(trip.fareInPaise()) : "-"));
        }
    }

    private static void printDrivers(RideService service, Location from) {
        for (Driver driver : service.drivers()) {
            System.out.println("  " + Money.pad(driver.name(), 8)
                    + Money.pad(driver.vehicleType().toString(), 7)
                    + driver.ratingText() + "*  "
                    + Money.pad(driver.status().toString(), 11)
                    + driver.location().distanceMetresTo(from) + " m from " + from);
        }
    }
}
