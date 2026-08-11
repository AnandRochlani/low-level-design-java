/**
 * A point on a flat city grid, in metres. A real system stores latitude and
 * longitude and asks a geospatial index; this keeps the arithmetic integer
 * and the demo deterministic.
 */
public record Location(String name, int xMetres, int yMetres) {

    public int distanceMetresTo(Location other) {
        long dx = xMetres - other.xMetres;
        long dy = yMetres - other.yMetres;
        return (int) Math.round(Math.sqrt((double) (dx * dx + dy * dy)));
    }

    @Override
    public String toString() {
        return name;
    }
}
