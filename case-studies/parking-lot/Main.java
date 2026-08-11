import java.time.LocalDateTime;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {

        LocalDateTime day = LocalDateTime.of(2026, 8, 3, 0, 0);

        ParkingLot lot = new ParkingLot("Skyline Mall", new NearestFirstAllocation(), new HourlyPricing())
                .addFloor(new Floor(1)
                        .addSpots(SpotType.MOTORCYCLE, 1)
                        .addSpots(SpotType.COMPACT, 2)
                        .addSpots(SpotType.LARGE, 1))
                .addFloor(new Floor(2)
                        .addSpots(SpotType.MOTORCYCLE, 1)
                        .addSpots(SpotType.COMPACT, 1));

        Entrance gateA = new Entrance("Gate-A", lot);
        Entrance gateB = new Entrance("Gate-B", lot);
        ExitGate exitNorth = new ExitGate("Exit-North", lot);

        System.out.println(lot.name() + " | allocation=nearest-first | pricing=hourly");

        System.out.println("== 1. a car arrives ==");
        Ticket car = gateA.pressButton(new Car("MH01-AA-1111"), day.withHour(9)).orElseThrow();

        System.out.println("== 2. a truck arrives ==");
        Ticket truck = gateB.pressButton(new Truck("MH01-TT-9999"), day.withHour(9).withMinute(15)).orElseThrow();

        System.out.println("== 3. a bike takes the bike spot ==");
        gateA.pressButton(new Bike("MH02-BB-2222"), day.withHour(9).withMinute(30)).orElseThrow();

        System.out.println("== 4. next bike: floor 1 bike spot full, go up ==");
        gateB.pressButton(new Bike("MH02-BB-3333"), day.withHour(9).withMinute(45)).orElseThrow();

        System.out.println("== 5. fallback: no bike spots left, take a compact ==");
        gateA.pressButton(new Bike("MH02-BB-4444"), day.withHour(10)).orElseThrow();

        System.out.println("== 6. second truck: nothing large is free ==");
        Optional<Ticket> refused = gateB.pressButton(new Truck("MH01-TT-8888"), day.withHour(10).withMinute(15));
        System.out.println("  ticket issued? " + refused.isPresent());

        System.out.println("== 7. occupancy ==");
        lot.printOccupancy();

        System.out.println("== 8. car exits, hourly pricing ==");
        exitNorth.scan(car, day.withHour(11).withMinute(30));

        System.out.println("== 9. same lot, different pricing rule ==");
        lot.usePricing(new FlatPricing(5000));
        exitNorth.scan(truck, day.withHour(13));

        System.out.println("== 10. the refused truck tries again ==");
        gateB.pressButton(new Truck("MH01-TT-8888"), day.withHour(13).withMinute(5)).orElseThrow();

        System.out.println("== 11. occupancy ==");
        lot.printOccupancy();
    }
}
