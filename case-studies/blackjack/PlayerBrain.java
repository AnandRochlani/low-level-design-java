import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Where a player's decision comes from. A human at a keyboard, a scripted test player and
 * a basic-strategy bot are all the same shape, so {@code Table} never learns who is thinking.
 *
 * <p>This is the only place in the system where a genuine choice is made. The dealer has
 * {@link DealerPolicy} instead, and that difference is the point.
 */
public interface PlayerBrain {

    enum Action { HIT, STAND }

    Action decide(Hand hand, Card dealerUpCard);

    String name();
}

/** Plays a fixed list of actions, then stands. Makes a demo round reproducible. */
final class ScriptedBrain implements PlayerBrain {

    private final Deque<Action> script;

    ScriptedBrain(List<Action> actions) {
        this.script = new ArrayDeque<>(actions);
    }

    @Override
    public Action decide(Hand hand, Card dealerUpCard) {
        return script.isEmpty() ? Action.STAND : script.poll();
    }

    @Override
    public String name() {
        return "scripted";
    }
}

/** The cheapest sane bot: hit while below a threshold. Not basic strategy — deliberately. */
final class HitBelow implements PlayerBrain {

    private final int threshold;

    HitBelow(int threshold) {
        this.threshold = threshold;
    }

    @Override
    public Action decide(Hand hand, Card dealerUpCard) {
        return hand.total() < threshold ? Action.HIT : Action.STAND;
    }

    @Override
    public String name() {
        return "hit below " + threshold;
    }
}
