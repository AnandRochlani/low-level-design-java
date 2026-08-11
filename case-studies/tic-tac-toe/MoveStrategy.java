import java.util.List;
import java.util.Random;

/**
 * How a player picks a cell. The one pattern that earns its place in this system:
 * Game asks for a move and never learns who is thinking.
 */
public interface MoveStrategy {

    /** @return {row, col} */
    int[] chooseMove(Board board, Mark mark);

    String name();
}

/** Picks uniformly from the free cells. Seeded, so every demo run is identical. */
final class RandomBot implements MoveStrategy {

    private final Random random;
    private final long seed;

    RandomBot(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    @Override
    public int[] chooseMove(Board board, Mark mark) {
        List<int[]> free = board.freeCells();
        return free.get(random.nextInt(free.size()));
    }

    @Override
    public String name() {
        return "RandomBot(seed=" + seed + ")";
    }
}

/** Win if you can, block if you must, otherwise fall back to random. */
final class BlockingBot implements MoveStrategy {

    private final Random random;
    private final long seed;
    private final ScanWinChecker hypothetical = new ScanWinChecker();
    private String lastReason = "";

    BlockingBot(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    @Override
    public int[] chooseMove(Board board, Mark mark) {
        List<int[]> free = board.freeCells();

        int[] win = firstWinningCell(board, free, mark);
        if (win != null) {
            lastReason = "win";
            return win;
        }
        int[] block = firstWinningCell(board, free, mark.other());
        if (block != null) {
            lastReason = "BLOCK";
            return block;
        }
        lastReason = "random";
        return free.get(random.nextInt(free.size()));
    }

    /** Why the last cell was chosen — for the demo output. */
    String lastReason() {
        return lastReason;
    }

    /** Try each free cell, ask the stateless checker, take it back. */
    private int[] firstWinningCell(Board board, List<int[]> free, Mark mark) {
        for (int[] cell : free) {
            board.place(cell[0], cell[1], mark);
            boolean wins = hypothetical.isWinningMove(board, cell[0], cell[1], mark);
            board.clear(cell[0], cell[1]);
            if (wins) {
                return cell;
            }
        }
        return null;
    }

    @Override
    public String name() {
        return "BlockingBot(seed=" + seed + ")";
    }
}
