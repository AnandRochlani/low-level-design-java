/**
 * The version everybody writes first: after every move, re-read the whole board.
 *
 * It ignores (row, col) entirely — it re-derives from scratch what it already knew.
 * Correct, and O(N^2) per move. Kept in the project on purpose: it is also the
 * cheapest way for a bot to ask "would this hypothetical move win?", because it
 * carries no state.
 */
public final class ScanWinChecker implements WinChecker {

    private long cellReads;

    @Override
    public boolean isWinningMove(Board board, int row, int col, Mark mark) {
        int n = board.size();

        for (int r = 0; r < n; r++) {
            if (allSame(board, mark, r, 0, 0, 1, n)) {
                return true;
            }
        }
        for (int c = 0; c < n; c++) {
            if (allSame(board, mark, 0, c, 1, 0, n)) {
                return true;
            }
        }
        if (allSame(board, mark, 0, 0, 1, 1, n)) {
            return true;
        }
        return allSame(board, mark, 0, n - 1, 1, -1, n);
    }

    private boolean allSame(Board board, Mark mark, int r, int c, int dr, int dc, int n) {
        for (int i = 0; i < n; i++) {
            cellReads++;
            if (board.at(r + i * dr, c + i * dc) != mark) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long cellReads() {
        return cellReads;
    }

    public void resetReads() {
        cellReads = 0;
    }
}
