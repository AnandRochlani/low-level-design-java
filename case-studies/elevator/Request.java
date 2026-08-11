/**
 * A single button press.
 *
 * CAR  = an internal button, pressed inside the car by a passenger already on board.
 *        It names a destination floor and carries no direction.
 * HALL = an external button, pressed on a landing by someone waiting.
 *        It names a floor AND the direction that person wants to travel.
 *
 * That second field is the whole reason a hall call and a car call are not the
 * same object: the scheduler needs the direction to decide whether stopping
 * here is useful to this passenger or just an annoyance to the ones on board.
 */
public final class Request {

    public enum Source { CAR, HALL }

    private final Source source;
    private final int floor;
    private final Direction direction;
    private final int createdAtTick;

    private Request(Source source, int floor, Direction direction, int createdAtTick) {
        this.source = source;
        this.floor = floor;
        this.direction = direction;
        this.createdAtTick = createdAtTick;
    }

    public static Request hall(int floor, Direction direction, int tick) {
        if (direction != Direction.UP && direction != Direction.DOWN) {
            throw new IllegalArgumentException("a hall call must be UP or DOWN");
        }
        return new Request(Source.HALL, floor, direction, tick);
    }

    public static Request car(int floor, int tick) {
        return new Request(Source.CAR, floor, Direction.IDLE, tick);
    }

    public Source source()      { return source; }
    public int floor()          { return floor; }
    public Direction direction(){ return direction; }
    public int createdAtTick()  { return createdAtTick; }

    /** true when this request is already satisfied by a car heading in direction d. */
    public boolean servedBy(Direction d) {
        return source == Source.CAR || direction == d;
    }

    /** Two presses of the same lit button are one request. */
    public boolean sameButtonAs(Request other) {
        return this.source == other.source
                && this.floor == other.floor
                && this.direction == other.direction;
    }

    /** Compact trace label: 5^ = hall up at 5, 9v = hall down at 9, 8* = car button 8. */
    public String label() {
        String mark = switch (source) {
            case CAR -> "*";
            case HALL -> direction == Direction.UP ? "^" : "v";
        };
        return floor + mark;
    }

    @Override
    public String toString() {
        return label();
    }
}
