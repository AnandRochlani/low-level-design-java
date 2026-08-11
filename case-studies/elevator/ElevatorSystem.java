import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The controller. It owns the pending requests and one car, and it advances
 * time one tick at a time.
 *
 * Note what it does NOT contain: any opinion about where to go. Every routing
 * decision is delegated to the SchedulingStrategy, which is why swapping FCFS
 * for LOOK in Main changes the behaviour without touching this file.
 */
public class ElevatorSystem {

    private final ElevatorCar car;
    private final List<Request> pending = new ArrayList<>();
    private SchedulingStrategy strategy;

    public ElevatorSystem(ElevatorCar car, SchedulingStrategy strategy) {
        this.car = car;
        this.strategy = strategy;
    }

    public ElevatorCar car() { return car; }

    public boolean hasWork() { return !pending.isEmpty(); }

    /** The swap is a setter. Peak-hour policy switching is this line, called at 08:00. */
    public void setStrategy(SchedulingStrategy strategy) {
        this.strategy = strategy;
    }

    /** A button press. Pressing an already-lit button is a no-op, exactly like the real thing. */
    public void submit(Request request) {
        for (Request existing : pending) {
            if (existing.sameButtonAs(request)) {
                return;
            }
        }
        pending.add(request);
    }

    /**
     * One tick of simulated time. The car either opens its doors or moves one
     * floor -- never both. Returns the requests served this tick so the caller
     * can react (in Main, boarding passengers press their own buttons).
     */
    public List<Request> step(int tick) {
        List<Request> served = new ArrayList<>();

        if (pending.isEmpty()) {
            car.goIdle();
            log(tick, "IDLE  nothing pending");
            return served;
        }

        served = strategy.requestsToServeAt(car, pending);
        if (!served.isEmpty()) {
            pending.removeAll(served);
            car.openDoors();
            log(tick, "OPEN  served " + labels(served));
            return served;
        }

        car.closeDoors();
        Direction next = strategy.nextDirection(car, pending);
        if (next == Direction.IDLE) {
            car.goIdle();
            log(tick, "IDLE  nothing reachable");
            return served;
        }

        int from = car.currentFloor();
        car.moveOneFloor(next);
        log(tick, "MOVE  " + from + " -> " + car.currentFloor());
        return served;
    }

    private void log(int tick, String event) {
        System.out.printf("  t=%02d  car@%2d  dir=%-4s  %-26s pending=%s%n",
                tick, car.currentFloor(), car.direction(), event, labels(pending));
    }

    private String labels(List<Request> requests) {
        return requests.stream().map(Request::label).collect(Collectors.joining(", ", "[", "]"));
    }
}
