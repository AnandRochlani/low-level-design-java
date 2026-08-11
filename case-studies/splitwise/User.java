/** A person in the system. State yes, behaviour barely, identity by id. */
public record User(String id, String name) {

    @Override
    public String toString() {
        return name;
    }
}
