import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the SAME morning-rush request sequence through two schedulers and
 * measures the difference in floors travelled.
 *
 * Building: floors 0..10, one car, parked at 0.
 */
public class Main {

    private static final int MIN_FLOOR = 0;
    private static final int MAX_FLOOR = 10;
    private static final int START_FLOOR = 0;
    private static final int TICK_LIMIT = 200;

    /** Hall calls: (tick pressed, floor, direction the person wants to travel). */
    private record Arrival(int tick, int floor, Direction direction) { }

    private static final List<Arrival> ARRIVALS = List.of(
            new Arrival(0, 3, Direction.UP),
            new Arrival(0, 9, Direction.DOWN),
            new Arrival(1, 5, Direction.UP),
            new Arrival(2, 7, Direction.DOWN),
            new Arrival(3, 1, Direction.UP));

    /** Where each waiting passenger presses once they are inside the car. */
    private static final Map<Integer, Integer> BOARDING = new LinkedHashMap<>();
    static {
        BOARDING.put(3, 8);
        BOARDING.put(9, 1);
        BOARDING.put(5, 10);
        BOARDING.put(7, 0);
        BOARDING.put(1, 6);
    }

    public static void main(String[] args) {
        System.out.println("Building: floors " + MIN_FLOOR + ".." + MAX_FLOOR
                + ", 1 car, parked at " + START_FLOOR);
        System.out.println("Hall calls: 3^ @t0, 9v @t0, 5^ @t1, 7v @t2, 1^ @t3");
        System.out.println("Boarding:   3->8, 9->1, 5->10, 7->0, 1->6");
        System.out.println("Legend:     5^ = hall call up, 9v = hall call down, 8* = car button");

        Result fcfs = simulate(new FcfsStrategy());
        Result look = simulate(new LookStrategy());

        System.out.println();
        System.out.println("================================================================");
        System.out.println(" COMPARISON  (identical request sequence, identical door policy)");
        System.out.println("================================================================");
        System.out.printf("  %-6s floors travelled = %3d   stops = %2d   ticks = %3d%n",
                fcfs.name, fcfs.floors, fcfs.stops, fcfs.ticks);
        System.out.printf("  %-6s floors travelled = %3d   stops = %2d   ticks = %3d%n",
                look.name, look.floors, look.stops, look.ticks);
        int saved = fcfs.floors - look.floors;
        System.out.printf("  LOOK saves %d floors -- %.1f%% less travel, same 10 passengers.%n",
                saved, 100.0 * saved / fcfs.floors);
    }

    private static Result simulate(SchedulingStrategy strategy) {
        ElevatorCar car = new ElevatorCar(1, START_FLOOR, MIN_FLOOR, MAX_FLOOR);
        ElevatorSystem system = new ElevatorSystem(car, strategy);

        System.out.println();
        System.out.println("================================================================");
        System.out.println(" SCHEDULER: " + strategy.name());
        System.out.println("================================================================");

        int tick = 0;
        for (; tick < TICK_LIMIT; tick++) {
            for (Arrival a : ARRIVALS) {
                if (a.tick() == tick) {
                    system.submit(Request.hall(a.floor(), a.direction(), tick));
                }
            }
            if (!system.hasWork() && tick > 3) {
                System.out.println("  -- all requests served at t=" + tick + " --");
                break;
            }

            List<Request> served = system.step(tick);

            for (Request r : served) {
                if (r.source() == Request.Source.HALL) {
                    Integer destination = BOARDING.get(r.floor());
                    if (destination != null) {
                        system.submit(Request.car(destination, tick));
                        System.out.println("        passenger boards at " + r.floor()
                                + " and presses " + destination);
                    }
                }
            }
        }

        System.out.printf("  %s done: %d floors travelled, %d stops, %d ticks%n",
                strategy.name(), car.floorsTravelled(), car.stopsMade(), tick);
        return new Result(strategy.name(), car.floorsTravelled(), car.stopsMade(), tick);
    }

    private record Result(String name, int floors, int stops, int ticks) { }
}
