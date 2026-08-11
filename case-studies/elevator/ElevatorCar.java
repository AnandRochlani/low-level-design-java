/**
 * The physical car. It knows where it is, which way it is pointing and what it
 * is doing right now -- and nothing at all about who is waiting or why.
 * All routing decisions live in a SchedulingStrategy.
 */
public class ElevatorCar {

    public enum CarState { IDLE, MOVING, DOORS_OPEN }

    private final int id;
    private final int minFloor;
    private final int maxFloor;

    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private CarState state = CarState.IDLE;

    private int floorsTravelled = 0;
    private int stopsMade = 0;

    public ElevatorCar(int id, int startFloor, int minFloor, int maxFloor) {
        this.id = id;
        this.currentFloor = startFloor;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
    }

    public int id()                { return id; }
    public int currentFloor()      { return currentFloor; }
    public Direction direction()   { return direction; }
    public CarState state()        { return state; }
    public int floorsTravelled()   { return floorsTravelled; }
    public int stopsMade()         { return stopsMade; }

    void moveOneFloor(Direction d) {
        int next = currentFloor + d.step();
        if (next < minFloor || next > maxFloor) {
            throw new IllegalStateException("car " + id + " cannot move past the shaft: " + next);
        }
        currentFloor = next;
        direction = d;
        state = CarState.MOVING;
        floorsTravelled++;
    }

    void openDoors() {
        state = CarState.DOORS_OPEN;
        stopsMade++;
    }

    void goIdle() {
        state = CarState.IDLE;
        direction = Direction.IDLE;
    }

    void closeDoors() {
        if (state == CarState.DOORS_OPEN) {
            state = CarState.MOVING;
        }
    }
}
