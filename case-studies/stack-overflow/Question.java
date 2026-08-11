import java.util.ArrayList;
import java.util.List;

/**
 * A Post that also has a title, tags, answers and (maybe) an accepted answer.
 * Those four things are the entire difference between a Question and an Answer.
 */
public final class Question extends Post {

    public enum Status { OPEN, CLOSED }

    private final String title;
    private final List<String> tags;
    private final List<Answer> answers = new ArrayList<>();
    private Answer acceptedAnswer;
    private Status status = Status.OPEN;

    public Question(String id, User author, String title, String body, List<String> tags) {
        super(id, author, body);
        this.title = title;
        this.tags = List.copyOf(tags);   // ordered copy of an ordered list
    }

    @Override
    public String kind() { return "question"; }

    public String title() { return title; }
    public List<String> tags() { return tags; }
    public List<Answer> answers() { return List.copyOf(answers); }
    public Answer acceptedAnswer() { return acceptedAnswer; }
    public boolean isAnswered() { return acceptedAnswer != null; }
    public Status status() { return status; }

    void addAnswer(Answer answer) {
        answers.add(answer);
    }

    void accept(Answer answer) {
        if (acceptedAnswer != null) {
            throw new IllegalStateException(id() + " already accepted " + acceptedAnswer.id());
        }
        this.acceptedAnswer = answer;
        answer.markAccepted();
    }

    void close() { this.status = Status.CLOSED; }
    void reopen() { this.status = Status.OPEN; }
}
