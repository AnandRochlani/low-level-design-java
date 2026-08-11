import java.util.EnumMap;
import java.util.Map;

/**
 * The reputation rules, as a table.
 *
 * Nothing in Post, Question, Answer or StackOverflow mentions reputation. This
 * class listens to the same events everyone else listens to and moves numbers.
 */
public final class ReputationEngine implements EventBus.Listener {

    /** The whole rulebook. Read it top to bottom and you know the scoring system. */
    public enum Rule {
        ANSWER_UPVOTED,
        QUESTION_UPVOTED,
        POST_DOWNVOTED,
        DOWNVOTE_CAST,
        ANSWER_ACCEPTED
    }

    /** EnumMap: fixed keys, declaration order, no hashing, no random iteration. */
    private static final Map<Rule, Integer> POINTS = new EnumMap<>(Rule.class);
    static {
        POINTS.put(Rule.ANSWER_UPVOTED,   +10);
        POINTS.put(Rule.QUESTION_UPVOTED,  +5);
        POINTS.put(Rule.POST_DOWNVOTED,    -2);
        POINTS.put(Rule.DOWNVOTE_CAST,     -1);
        POINTS.put(Rule.ANSWER_ACCEPTED,  +15);
    }

    @Override
    public void on(DomainEvent event) {
        switch (event) {
            case DomainEvent.PostVoted voted -> {
                if (voted.type() == VoteType.UP) {
                    apply(voted.post().author(),
                          voted.post() instanceof Answer ? Rule.ANSWER_UPVOTED : Rule.QUESTION_UPVOTED);
                } else {
                    apply(voted.post().author(), Rule.POST_DOWNVOTED);
                    apply(voted.voter(), Rule.DOWNVOTE_CAST);
                }
            }
            case DomainEvent.AnswerAccepted accepted ->
                    apply(accepted.answer().author(), Rule.ANSWER_ACCEPTED);
            default -> { /* posting and commenting are worth nothing. Deliberately. */ }
        }
    }

    private void apply(User user, Rule rule) {
        int delta = POINTS.get(rule);
        int before = user.reputation();
        user.addReputation(delta);
        int after = user.reputation();
        String note = after == before + delta ? "" : "  (floored at " + User.FLOOR + ")";
        System.out.println("     [rep]   " + pad(user.name()) + before + " -> " + after
                + "   " + signed(delta) + " " + rule + note);
    }

    private static String signed(int delta) {
        return delta >= 0 ? "+" + delta : String.valueOf(delta);
    }

    private static String pad(String name) {
        StringBuilder padded = new StringBuilder(name);
        while (padded.length() < 8) {
            padded.append(' ');
        }
        return padded.toString();
    }
}
