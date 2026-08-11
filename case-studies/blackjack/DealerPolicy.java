/**
 * The dealer's rulebook. Not a decision — a lookup.
 *
 * <p>The dealer never chooses anything in blackjack: given a hand, the house rule says
 * hit or stand and that is the end of it. Which rulebook is in force is printed on the
 * felt of the table and varies by casino, which is exactly what makes this a Strategy
 * rather than an {@code if} inside the dealer.
 */
public interface DealerPolicy {

    String name();

    boolean shouldHit(Hand dealerHand);
}

/** S17: the dealer stands on every 17, soft or hard. Better for the player. */
final class StandOnAll17 implements DealerPolicy {

    @Override
    public String name() {
        return "S17 (stand on all 17s)";
    }

    @Override
    public boolean shouldHit(Hand dealerHand) {
        return dealerHand.total() < 17;
    }
}

/** H17: the dealer hits a SOFT 17, because A+6 cannot bust on one more card. */
final class HitOnSoft17 implements DealerPolicy {

    @Override
    public String name() {
        return "H17 (hit on soft 17)";
    }

    @Override
    public boolean shouldHit(Hand dealerHand) {
        Hand.Score score = dealerHand.score();
        return score.total() < 17 || (score.total() == 17 && score.soft());
    }
}
