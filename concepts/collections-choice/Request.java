/** An elevator hall call: which floor, and when it was pressed. */
public record Request(int floor, int pressedAtSecond) {

    public int distanceFrom(int current) {
        return Math.abs(floor - current);
    }

    @Override
    public String toString() {
        return "floor " + floor + " (pressed t=" + pressedAtSecond + "s)";
    }
}
