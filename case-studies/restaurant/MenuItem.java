import java.util.List;

/**
 * A priced thing on the menu. Value object: no identity of its own, no behaviour
 * beyond its data -> record.
 *
 * `course` is the KITCHEN course, i.e. when it gets fired, not a menu category.
 */
public record MenuItem(String code, String name, int pricePaise, Course course) {

    public String describe() {
        return name + " (" + code + ")";
    }
}

/** The order in which food leaves the kitchen. Fired one course at a time. */
enum Course {
    STARTERS, MAINS, DESSERTS;

    static List<Course> firingOrder() {
        return List.of(STARTERS, MAINS, DESSERTS);
    }
}
