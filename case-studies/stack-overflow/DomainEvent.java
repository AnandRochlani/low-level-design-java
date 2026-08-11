/**
 * Everything that HAPPENS on the site, as data.
 *
 * The service publishes these and then forgets about them. It does not know
 * that reputation exists, that badges exist, or that anyone is notified.
 */
public sealed interface DomainEvent {

    record QuestionPosted(Question question) implements DomainEvent { }

    record AnswerPosted(Answer answer) implements DomainEvent { }

    record PostVoted(Post post, User voter, VoteType type) implements DomainEvent { }

    record AnswerAccepted(Question question, Answer answer) implements DomainEvent { }

    record CommentAdded(Post post, Comment comment) implements DomainEvent { }
}
