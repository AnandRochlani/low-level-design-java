import java.util.EnumMap;
import java.util.Map;

/**
 * A test double for Clock: each side burns a fixed, scripted amount of
 * time per turn. Deterministic, instant, no Thread.sleep anywhere.
 */
class ScriptedClock implements Clock {

    private final Map<Color, Long> remaining = new EnumMap<>(Color.class);
    private final Map<Color, Long> spendPerTurn = new EnumMap<>(Color.class);

    public ScriptedClock(long budgetMillis) {
        for (Color c : Color.values()) {
            remaining.put(c, budgetMillis);
            spendPerTurn.put(c, 0L);
        }
    }

    public void spends(Color color, long millisPerTurn) {
        spendPerTurn.put(color, millisPerTurn);
    }

    @Override
    public void startTurn(Color color) {
        // a real clock would note System.nanoTime() here
    }

    @Override
    public void endTurn(Color color) {
        remaining.put(color, remaining.get(color) - spendPerTurn.get(color));
    }

    @Override
    public long remainingMillis(Color color) {
        return remaining.get(color);
    }
}
