import java.util.ArrayList;
import java.util.List;

/**
 * A member of the site. Reputation is stored here but is NEVER edited from
 * voting code — only the ReputationEngine, listening to the event stream,
 * moves this number.
 */
public final class User {

    /** Reputation can never fall below this. New users start here too. */
    public static final int FLOOR = 1;

    private final String id;
    private final String name;
    private int reputation = FLOOR;
    private final List<Badge> badges = new ArrayList<>();

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String id() { return id; }
    public String name() { return name; }
    public int reputation() { return reputation; }
    public List<Badge> badges() { return List.copyOf(badges); }

    /** Package-private: only the reputation engine may move this number. */
    void addReputation(int delta) {
        this.reputation = Math.max(FLOOR, this.reputation + delta);
    }

    /** Package-private. Returns false if the user already holds the badge. */
    boolean awardBadge(Badge badge) {
        if (badges.contains(badge)) {
            return false;
        }
        badges.add(badge);
        return true;
    }

    @Override
    public String toString() { return name; }
}

/** Badges are data. Adding one is a new enum constant plus a new listener rule. */
enum Badge {
    GOOD_ANSWER("Good Answer", "an answer reached a score of 2"),
    FIRST_ACCEPT("First Accept", "your answer was accepted"),
    CURATOR("Curator", "you accepted an answer on your own question");

    private final String label;
    private final String why;

    Badge(String label, String why) {
        this.label = label;
        this.why = why;
    }

    public String label() { return label; }
    public String why() { return why; }
}
