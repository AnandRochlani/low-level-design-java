import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The building: what types are sold, and which physical rooms exist. Nothing about dates. */
public class Hotel {

    private final String name;
    private final Map<String, RoomType> types = new LinkedHashMap<>();
    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public Hotel(String name) {
        this.name = name;
    }

    public void addType(RoomType type) { types.put(type.code(), type); }

    public void addRoom(Room room) { rooms.put(room.number(), room); }

    public RoomType type(String code) { return types.get(code); }

    public Collection<RoomType> types() { return types.values(); }

    public Room room(String number) { return rooms.get(number); }

    public List<Room> roomsOfType(String typeCode) {
        return rooms.values().stream().filter(r -> r.typeCode().equals(typeCode)).toList();
    }

    /** Physically sellable right now - NOT the same thing as "available for those dates". */
    public List<Room> readyRoomsOfType(String typeCode) {
        return roomsOfType(typeCode).stream().filter(r -> r.status() == Room.Status.READY).toList();
    }

    public String name() { return name; }
}
