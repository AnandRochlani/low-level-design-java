/**
 * Turn order, legality, and when to stop. It owns the Board and a WinChecker
 * and never implements either job itself.
 */
public final class Game {

    private final Board board;
    private final WinChecker checker;

    private Mark turn = Mark.X;
    private Mark winner;
    private boolean over;

    public Game(Board board, WinChecker checker) {
        this.board = board;
        this.checker = checker;
    }

    public Board board() {
        return board;
    }

    public Mark turn() {
        return turn;
    }

    public Mark winner() {
        return winner;
    }

    public boolean isOver() {
        return over;
    }

    public MoveResult play(Mark mark, int row, int col) {
        if (over) {
            return new MoveResult(MoveStatus.GAME_OVER, mark, row, col, "game already finished");
        }
        if (mark != turn) {
            return new MoveResult(MoveStatus.NOT_YOUR_TURN, mark, row, col, "it is " + turn + "'s turn");
        }
        if (!board.inBounds(row, col)) {
            return new MoveResult(MoveStatus.OUT_OF_BOUNDS, mark, row, col,
                    "board is " + board.size() + "x" + board.size());
        }
        if (!board.isFree(row, col)) {
            return new MoveResult(MoveStatus.OCCUPIED, mark, row, col,
                    "already holds " + board.at(row, col));
        }

        board.place(row, col, mark);

        boolean won = checker.isWinningMove(board, row, col, mark);
        String trace = (checker instanceof CounterWinChecker counters) ? counters.lastTrace() : "";

        if (won) {
            over = true;
            winner = mark;
            return new MoveResult(MoveStatus.WIN, mark, row, col, trace);
        }
        if (board.isFull()) {
            over = true;
            return new MoveResult(MoveStatus.DRAW, mark, row, col, trace);
        }

        turn = turn.other();
        return new MoveResult(MoveStatus.OK, mark, row, col, trace);
    }

    /** Convenience for bot games: whoever's turn it is is asked for a move. */
    public MoveResult playTurn(MoveStrategy strategy) {
        int[] cell = strategy.chooseMove(board, turn);
        return play(turn, cell[0], cell[1]);
    }
}
