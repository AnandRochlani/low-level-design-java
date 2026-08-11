/**
 * A point on a city grid, in whole kilometres.
 *
 * Integers on a grid, not latitude/longitude doubles: the demo has to print the
 * same distances on every machine, and "how do I do geo properly" is a
 * follow-up question, not the design.
 */
public record Location(String area, int x, int y) {

    /** Manhattan distance -- roads are a grid, so this is closer to truth than a straight line. */
    public int kmTo(Location other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    @Override
    public String toString() {
        return area;
    }
}
