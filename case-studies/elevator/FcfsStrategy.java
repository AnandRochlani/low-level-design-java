import java.util.ArrayList;
import java.util.List;

/**
 * The scheduler almost every candidate writes first: a queue.
 *
 * Whoever pressed first gets driven to first. The car drives to that floor,
 * opens the doors, then drives to the next-oldest request -- even if that means
 * sailing straight past three people it could have picked up on the way.
 *
 * It is correct. Nobody starves. It is also enormously wasteful, and the run
 * in Main measures exactly how wasteful.
 */
public class FcfsStrategy implements SchedulingStrategy {

    @Override
    public String name() {
        return "FCFS";
    }

    @Override
    public List<Request> requestsToServeAt(ElevatorCar car, List<Request> pending) {
        List<Request> serve = new ArrayList<>();
        if (pending.isEmpty()) {
            return serve;
        }
        Request head = pending.get(0);          // oldest press wins, always
        if (head.floor() != car.currentFloor()) {
            return serve;                       // not our target -- do not stop
        }
        for (Request r : pending) {             // once stopped, clear this floor
            if (r.floor() == car.currentFloor()) {
                serve.add(r);
            }
        }
        return serve;
    }

    @Override
    public Direction nextDirection(ElevatorCar car, List<Request> pending) {
        if (pending.isEmpty()) {
            return Direction.IDLE;
        }
        int target = pending.get(0).floor();
        if (target > car.currentFloor()) return Direction.UP;
        if (target < car.currentFloor()) return Direction.DOWN;
        return Direction.IDLE;
    }
}
