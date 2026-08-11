import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The service. It enforces the voting rules, mutates the posts, and publishes
 * an event. It does not know what reputation is.
 */
public final class StackOverflow {

    private final EventBus bus;
    private final Map<String, Question> questions = new LinkedHashMap<>();
    private final Map<String, List<Question>> byTag = new LinkedHashMap<>();

    private int questionSeq = 0;
    private int answerSeq = 0;
    private int commentSeq = 0;

    public StackOverflow(EventBus bus) {
        this.bus = bus;
    }

    public Question ask(User author, String title, String body, List<String> tags) {
        Question question = new Question("Q-" + (++questionSeq), author, title, body, tags);
        questions.put(question.id(), question);
        for (String tag : tags) {
            byTag.computeIfAbsent(tag, key -> new ArrayList<>()).add(question);
        }
        System.out.println("  " + question.id() + "  " + author.name() + " asks: \"" + title + "\"  tags=" + tags);
        bus.publish(new DomainEvent.QuestionPosted(question));
        return question;
    }

    public Answer answer(Question question, User author, String body) {
        Answer answer = new Answer("A-" + (++answerSeq), author, body, question);
        question.addAnswer(answer);
        System.out.println("  " + answer.id() + "  " + author.name() + " answers " + question.id()
                + ": \"" + body + "\"");
        bus.publish(new DomainEvent.AnswerPosted(answer));
        return answer;
    }

    /** The two rules that keep voting honest. Both checked here, before anything moves. */
    public boolean vote(Post post, User voter, VoteType type) {
        if (post.author().id().equals(voter.id())) {
            System.out.println("  x  " + voter.name() + " cannot vote on their own " + post.kind()
                    + " " + post.id());
            return false;
        }
        if (post.hasVoted(voter)) {
            System.out.println("  x  " + voter.name() + " has already voted on " + post.id());
            return false;
        }
        post.recordVote(voter, type);
        System.out.println("  " + (type == VoteType.UP ? "^" : "v") + "  " + voter.name() + " "
                + type.name().toLowerCase() + "votes " + post.id()
                + "  (" + post.kind() + " by " + post.author().name() + ", score now " + post.score() + ")");
        bus.publish(new DomainEvent.PostVoted(post, voter, type));
        return true;
    }

    /** Only the asker accepts, and only once. */
    public boolean accept(Question question, Answer answer, User actor) {
        if (!question.author().id().equals(actor.id())) {
            System.out.println("  x  only " + question.author().name() + " may accept an answer on "
                    + question.id());
            return false;
        }
        if (question.isAnswered()) {
            System.out.println("  x  " + question.id() + " already accepted "
                    + question.acceptedAnswer().id());
            return false;
        }
        question.accept(answer);
        System.out.println("  *  " + actor.name() + " accepts " + answer.id() + " on " + question.id());
        bus.publish(new DomainEvent.AnswerAccepted(question, answer));
        return true;
    }

    public Comment comment(Post post, User author, String text) {
        Comment comment = new Comment("C-" + (++commentSeq), author, text);
        post.addComment(comment);
        System.out.println("  -  " + comment.id() + " on " + post.id() + "  " + comment);
        bus.publish(new DomainEvent.CommentAdded(post, comment));
        return comment;
    }

    /** Tag lookup is a map. Full-text search is NOT in scope - see the debrief. */
    public List<Question> byTag(String tag) {
        return List.copyOf(byTag.getOrDefault(tag, List.of()));
    }

}
