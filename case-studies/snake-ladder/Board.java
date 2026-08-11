import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The board is a size and a lookup table of jumps, keyed by the square you land on.
 * There is no Snake class and no Ladder class, and no separate map for each.
 */
public final class Board {

    private final int size;
    private final Map<Integer, Jump> jumpsByStart = new LinkedHashMap<>();

    public Board(int size, List<Jump> jumps) {
        if (size < 2) {
            throw new IllegalArgumentException("a board needs at least 2 squares");
        }
        this.size = size;
        for (Jump jump : jumps) {
            if (jump.start() < 1 || jump.start() >= size) {
                throw new IllegalArgumentException("jump starts off the board: " + jump);
            }
            if (jump.end() < 1 || jump.end() > size) {
                throw new IllegalArgumentException("jump ends off the board: " + jump);
            }
            Jump clash = jumpsByStart.put(jump.start(), jump);
            if (clash != null) {
                throw new IllegalArgumentException("two jumps start on square " + jump.start()
                        + ": " + clash + " and " + jump);
            }
        }
        rejectCycles();
    }

    /** Construction-time validation: a chain of jumps must always terminate. */
    private void rejectCycles() {
        for (Integer start : jumpsByStart.keySet()) {
            Set<Integer> seen = new HashSet<>();
            int current = start;
            Jump jump = jumpsByStart.get(current);
            while (jump != null) {
                if (!seen.add(current)) {
                    throw new IllegalArgumentException(
                            "jump chain from square " + start + " never ends - cycle at square " + current);
                }
                current = jump.end();
                jump = jumpsByStart.get(current);
            }
        }
    }

    public int finalSquare() {
        return size;
    }

    public int jumpCount() {
        return jumpsByStart.size();
    }

    /**
     * Every jump that fires when a token lands on {@code square}, in the order they fire.
     * Usually empty. Sometimes one. Occasionally two — a ladder onto a snake's head.
     */
    public List<Jump> chainFrom(int square) {
        List<Jump> fired = new ArrayList<>();
        int current = square;
        Jump jump = jumpsByStart.get(current);
        while (jump != null) {
            fired.add(jump);
            current = jump.end();
            jump = jumpsByStart.get(current);
        }
        return fired;
    }
}
