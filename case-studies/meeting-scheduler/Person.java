import java.time.ZoneId;

/** A human with a home time zone. The zone is how we render times, never how we store them. */
public record Person(String id, String name, ZoneId homeZone) {

    @Override
    public String toString() {
        return name;
    }
}
