/**
 * Badges. Added to the system AFTER voting was written and working — and not
 * one line of Post, Answer, StackOverflow or ReputationEngine changed to let it in.
 *
 * That is Open/Closed, demonstrated rather than claimed.
 */
public final class BadgeEngine implements EventBus.Listener {

    private static final int GOOD_ANSWER_SCORE = 2;

    @Override
    public void on(DomainEvent event) {
        switch (event) {
            case DomainEvent.PostVoted voted -> {
                if (voted.post() instanceof Answer answer && answer.score() >= GOOD_ANSWER_SCORE) {
                    grant(answer.author(), Badge.GOOD_ANSWER);
                }
            }
            case DomainEvent.AnswerAccepted accepted -> {
                grant(accepted.answer().author(), Badge.FIRST_ACCEPT);
                grant(accepted.question().author(), Badge.CURATOR);
            }
            default -> { }
        }
    }

    private void grant(User user, Badge badge) {
        if (user.awardBadge(badge)) {
            System.out.println("     [badge] " + user.name() + " earns \"" + badge.label()
                    + "\" - " + badge.why());
        }
    }
}
