import java.util.ArrayList;
import java.util.List;

/**
 * A dumb N x N grid.
 *
 * It knows two things: what is in a cell, and whether a placement is legal.
 * It does NOT know how you win — that lives behind {@link WinChecker}, which is
 * the seam that lets Connect-4 reuse this class unchanged.
 */
public final class Board {

    private final int size;
    private final Mark[][] cells;
    private int filled;

    public Board(int size) {
        if (size < 3) {
            throw new IllegalArgumentException("board must be at least 3x3, got " + size);
        }
        this.size = size;
        this.cells = new Mark[size][size];
    }

    public int size() {
        return size;
    }

    public Mark at(int row, int col) {
        return cells[row][col];
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public boolean isFree(int row, int col) {
        return cells[row][col] == null;
    }

    /** Caller has already validated bounds and freeness. */
    public void place(int row, int col, Mark mark) {
        cells[row][col] = mark;
        filled++;
    }

    /** Used by bots to try a move and take it back. */
    public void clear(int row, int col) {
        if (cells[row][col] != null) {
            cells[row][col] = null;
            filled--;
        }
    }

    public boolean isFull() {
        return filled == size * size;
    }

    public int filled() {
        return filled;
    }

    /** Row-major order, so every bot that walks this list is deterministic. */
    public List<int[]> freeCells() {
        List<int[]> free = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (cells[r][c] == null) {
                    free.add(new int[] { r, c });
                }
            }
        }
        return free;
    }

    public String render(String indent) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            sb.append(indent);
            for (int c = 0; c < size; c++) {
                sb.append(cells[r][c] == null ? "." : cells[r][c].name());
                if (c < size - 1) {
                    sb.append(' ');
                }
            }
            if (r < size - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}
