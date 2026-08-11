/** A person who requests trips. State yes, behaviour barely, identity by id. */
public record Rider(String id, String name) {

    @Override
    public String toString() {
        return name;
    }
}
