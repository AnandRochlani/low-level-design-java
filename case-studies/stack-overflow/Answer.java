/**
 * A Post that belongs to a Question and can be accepted.
 * Nine lines, because everything else it needs is already in Post.
 */
public final class Answer extends Post {

    private final Question question;
    private boolean accepted;

    public Answer(String id, User author, String body, Question question) {
        super(id, author, body);
        this.question = question;
    }

    @Override
    public String kind() { return "answer"; }

    public Question question() { return question; }
    public boolean isAccepted() { return accepted; }

    void markAccepted() { this.accepted = true; }
}
