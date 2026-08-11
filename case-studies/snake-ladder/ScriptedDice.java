/**
 * A die that rolls exactly what you tell it to. Not a game feature — a TEST feature.
 * This is how you demonstrate an edge case in a game built on randomness.
 */
public final class ScriptedDice implements Dice {

    private final int[] script;
    private int next;

    public ScriptedDice(int... script) {
        this.script = script.clone();
    }

    @Override
    public int roll() {
        if (next >= script.length) {
            throw new IllegalStateException("the script ran out after " + script.length + " rolls");
        }
        return script[next++];
    }

    @Override
    public String describe() {
        return "scripted";
    }
}
