import java.util.ArrayList;
import java.util.List;

/**
 * LOOK (the practical cousin of SCAN / "the elevator algorithm").
 *
 * Two rules, and that is the entire algorithm:
 *
 *   1. Keep going the way you are already going, stopping for every request
 *      that a car travelling this way can satisfy.
 *   2. When there is nothing left ahead of you, reverse.
 *
 * SCAN would run to the end of the shaft before reversing. LOOK "looks" first
 * and turns around at the last real request -- same idea, no wasted floors.
 *
 * The direction on a hall call is what makes rule 1 work: a car going UP does
 * not stop for someone who wants to go DOWN, because letting them on would
 * drag them the wrong way. The exception is the turnaround floor, where the
 * car is about to become a down car anyway, so it serves everything.
 */
public class LookStrategy implements SchedulingStrategy {

    @Override
    public String name() {
        return "LOOK";
    }

    @Override
    public List<Request> requestsToServeAt(ElevatorCar car, List<Request> pending) {
        List<Request> serve = new ArrayList<>();
        int here = car.currentFloor();
        Direction d = car.direction();

        boolean anythingBeyond = beyond(here, d, pending);

        for (Request r : pending) {
            if (r.floor() != here) {
                continue;
            }
            // IDLE car, or turnaround floor: nothing ahead, so serve everyone here.
            if (d == Direction.IDLE || !anythingBeyond || r.servedBy(d)) {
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
        int here = car.currentFloor();
        boolean above = pending.stream().anyMatch(r -> r.floor() > here);
        boolean below = pending.stream().anyMatch(r -> r.floor() < here);
        Direction d = car.direction();

        // Rule 1: hold course while there is work ahead.
        if (d == Direction.UP && above)   return Direction.UP;
        if (d == Direction.DOWN && below) return Direction.DOWN;

        // Rule 2: nothing ahead -- reverse.
        if (d == Direction.UP && below)   return Direction.DOWN;
        if (d == Direction.DOWN && above) return Direction.UP;

        // Starting from rest: head towards the nearest waiting request.
        if (above && below) {
            int nearestAbove = pending.stream().filter(r -> r.floor() > here)
                    .mapToInt(r -> r.floor() - here).min().orElse(Integer.MAX_VALUE);
            int nearestBelow = pending.stream().filter(r -> r.floor() < here)
                    .mapToInt(r -> here - r.floor()).min().orElse(Integer.MAX_VALUE);
            return nearestAbove <= nearestBelow ? Direction.UP : Direction.DOWN;
        }
        if (above) return Direction.UP;
        if (below) return Direction.DOWN;
        return Direction.IDLE;
    }

    private boolean beyond(int here, Direction d, List<Request> pending) {
        return switch (d) {
            case UP   -> pending.stream().anyMatch(r -> r.floor() > here);
            case DOWN -> pending.stream().anyMatch(r -> r.floor() < here);
            case IDLE -> false;
        };
    }
}
