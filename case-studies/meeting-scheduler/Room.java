/** A bookable room. Capacity is the only rule the room enforces about who may be inside it. */
public record Room(String id, String name, int capacity) {

    public Room {
        if (capacity < 1) {
            throw new IllegalArgumentException("a room seats at least one person");
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
