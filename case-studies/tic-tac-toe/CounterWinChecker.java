/**
 * O(1) per move. Four counters go up; if any of them hits N, that move won.
 *
 * rows[mark][r], cols[mark][c], diag[mark], anti[mark].
 * The board is never read. The state lives here, so this checker belongs to one
 * game and is thrown away with it.
 */
public final class CounterWinChecker implements WinChecker {

    private final int n;
    private final int[][] rows;   // [mark][row]
    private final int[][] cols;   // [mark][col]
    private final int[] diag;     // [mark]
    private final int[] anti;     // [mark]

    private String lastTrace = "";

    public CounterWinChecker(int n) {
        this.n = n;
        this.rows = new int[2][n];
        this.cols = new int[2][n];
        this.diag = new int[2];
        this.anti = new int[2];
    }

    @Override
    public boolean isWinningMove(Board board, int row, int col, Mark mark) {
        int m = mark.ordinal();

        int r = ++rows[m][row];
        int c = ++cols[m][col];
        int d = (row == col) ? ++diag[m] : diag[m];
        int a = (row + col == n - 1) ? ++anti[m] : anti[m];

        lastTrace = "row" + row + "=" + r + " col" + col + "=" + c
                  + " diag=" + d + " anti=" + a;

        return r == n || c == n || d == n || a == n;
    }

    /** The four counter values touched by the last move, for the demo output. */
    public String lastTrace() {
        return lastTrace;
    }

    @Override
    public long cellReads() {
        return 0;
    }
}
