/**
 * The rule for "did that move end the game".
 *
 * One method, called AFTER the mark has landed on (row, col). Everything the
 * game knows about winning goes through here — so swapping the implementation
 * swaps the rules, and the Board never notices.
 */
public interface WinChecker {

    boolean isWinningMove(Board board, int row, int col, Mark mark);

    /** Board cells this checker has read since it was created. Instrumentation only. */
    long cellReads();
}
