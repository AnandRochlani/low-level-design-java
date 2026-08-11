import java.util.List;

/**
 * The one seam in this design.
 *
 * The controller owns the request list and the car; the strategy answers two
 * questions per tick and nothing else:
 *
 *   1. do I open the doors here, and for whom?
 *   2. if not, which way do I move?
 *
 * Swap the implementation and the elevator behaves completely differently
 * without a single line of the controller changing. "Different ways to do the
 * same thing" -- Strategy.
 */
public interface SchedulingStrategy {

    String name();

    /** Requests satisfied by stopping at the car's current floor right now. Empty = don't stop. */
    List<Request> requestsToServeAt(ElevatorCar car, List<Request> pending);

    /** Which way to move this tick. IDLE means stay put. */
    Direction nextDirection(ElevatorCar car, List<Request> pending);
}
