import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The spine of the whole design.
 *
 * A Question and an Answer are both Posts: same author, same body, same votes,
 * same comments, same edit history. Everything that is true of "a thing people
 * vote on and comment on" lives here exactly once.
 */
public abstract sealed class Post permits Question, Answer {

    private final String id;
    private final User author;
    private String body;

    /** voterId -> the vote they cast. LinkedHashMap: iteration order is the order votes arrived. */
    private final Map<String, VoteType> votes = new LinkedHashMap<>();
    private final List<Comment> comments = new ArrayList<>();
    private final List<String> editHistory = new ArrayList<>();

    protected Post(String id, User author, String body) {
        this.id = id;
        this.author = author;
        this.body = body;
        this.editHistory.add(body);
    }

    public String id() { return id; }
    public User author() { return author; }
    public String body() { return body; }
    public List<Comment> comments() { return List.copyOf(comments); }
    public int revisions() { return editHistory.size(); }

    /** What this post is called in messages. The only thing subclasses must say. */
    public abstract String kind();

    /** Score is derived from the votes map — never a field anyone increments. */
    public int score() {
        int score = 0;
        for (VoteType vote : votes.values()) {
            score += vote.delta();
        }
        return score;
    }

    public boolean hasVoted(User user) {
        return votes.containsKey(user.id());
    }

    /**
     * Package-private: only the StackOverflow service records votes, and only
     * after it has checked the two rules. A double vote here is a bug in our
     * own code, so it throws.
     */
    void recordVote(User voter, VoteType type) {
        if (votes.containsKey(voter.id())) {
            throw new IllegalStateException(id + " already has a vote from " + voter.name());
        }
        votes.put(voter.id(), type);
    }

    void addComment(Comment comment) {
        comments.add(comment);
    }

    void edit(String newBody) {
        this.body = newBody;
        this.editHistory.add(newBody);
    }

    @Override
    public String toString() {
        return id + " (" + kind() + " by " + author.name() + ", score " + score() + ")";
    }
}

/** No identity, no behaviour, no votes of its own in this scope. A record. */
record Comment(String id, User author, String text) {
    @Override
    public String toString() { return author.name() + ": \"" + text + "\""; }
}

/** An up-vote is +1, a down-vote is -1. The arithmetic lives in the enum, not in an if. */
enum VoteType {
    UP(+1),
    DOWN(-1);

    private final int delta;

    VoteType(int delta) { this.delta = delta; }

    public int delta() { return delta; }
}
