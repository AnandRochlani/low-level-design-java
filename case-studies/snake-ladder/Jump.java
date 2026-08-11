/**
 * A jump is one rule: "landing on {@code start} teleports you to {@code end}".
 * A snake and a ladder are the SAME rule. The only difference is the sign.
 */
public record Jump(int start, int end) {

    public Jump {
        if (start == end) {
            throw new IllegalArgumentException("a jump cannot start and end on square " + start);
        }
    }

    public boolean isLadder() {
        return end > start;
    }

    public String label() {
        return isLadder() ? "LADDER" : "SNAKE ";
    }

    @Override
    public String toString() {
        return label().trim() + " " + start + " => " + end;
    }
}
