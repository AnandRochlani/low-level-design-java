/**
 * Tic-Tac-Toe demo driver.
 *
 * Everything below is deterministic: the bots are seeded with fixed seeds
 * (42 for the narrated game, 1..8 for the series), and every collection walked
 * by the demo is in row-major order. Two runs produce byte-identical output.
 */
public final class Main {

    public static void main(String[] args) {
        System.out.println("Tic-Tac-Toe | N x N board, win length = N | deterministic (fixed seeds)");

        scenario1_xWinsWithCounters();
        scenario2_theNaiveWay();
        scenario3_draw();
        scenario4_invalidMoves();
        scenario5_fourByFour();
        scenario6_bots();
        scenario7_series();
    }

    // ------------------------------------------------------------------ 1

    private static final int[][] X_WINS_3X3 = {
        { 0, 0 }, { 0, 1 }, { 1, 1 }, { 0, 2 }, { 2, 2 }
    };

    private static void scenario1_xWinsWithCounters() {
        System.out.println();
        System.out.println("== 1. a 3x3 game X wins - the counters as they update ==");

        Board board = new Board(3);
        CounterWinChecker checker = new CounterWinChecker(3);
        Game game = new Game(board, checker);

        for (int[] cell : X_WINS_3X3) {
            MoveResult result = game.play(game.turn(), cell[0], cell[1]);
            System.out.println("  " + result);
        }
        System.out.println(board.render("    "));
        System.out.println("  winner = " + game.winner()
                + "   board cells read by the checker : " + checker.cellReads());
    }

    // ------------------------------------------------------------------ 2

    private static void scenario2_theNaiveWay() {
        System.out.println();
        System.out.println("== 2. the same five moves, checked the naive way ==");

        Board board = new Board(3);
        ScanWinChecker checker = new ScanWinChecker();
        Game game = new Game(board, checker);

        long previous = 0;
        for (int[] cell : X_WINS_3X3) {
            MoveResult result = game.play(game.turn(), cell[0], cell[1]);
            long reads = checker.cellReads() - previous;
            previous = checker.cellReads();
            System.out.println("  " + pad(result.mark() + " (" + cell[0] + "," + cell[1] + ")", 10)
                    + " scan re-read " + reads + " board cells"
                    + (result.status() == MoveStatus.WIN ? "   -> " + result.mark() + " WINS" : ""));
        }
        System.out.println("  same winner : " + game.winner()
                + "   total board cells read : " + checker.cellReads() + "   (counters: 0)");

        System.out.println("  filling an N x N board, one check after every placement:");
        for (int n : new int[] { 3, 5, 10, 20 }) {
            ScanWinChecker scan = new ScanWinChecker();
            CounterWinChecker counters = new CounterWinChecker(n);
            Board grid = new Board(n);
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    Mark mark = ((r + c) % 2 == 0) ? Mark.X : Mark.O;
                    grid.place(r, c, mark);
                    scan.isWinningMove(grid, r, c, mark);
                    counters.isWinningMove(grid, r, c, mark);
                }
            }
            System.out.println("    " + pad(n + "x" + n, 7)
                    + pad(n * n + " moves", 12)
                    + "scan: " + pad(scan.cellReads() + " cell reads", 20)
                    + "counters: " + counters.cellReads() + " cell reads, "
                    + (4 * n * n) + " counter bumps");
        }
    }

    // ------------------------------------------------------------------ 3

    private static void scenario3_draw() {
        System.out.println();
        System.out.println("== 3. a draw ==");

        int[][] moves = {
            { 0, 0 }, { 0, 1 }, { 0, 2 }, { 1, 1 }, { 1, 0 },
            { 1, 2 }, { 2, 1 }, { 2, 0 }, { 2, 2 }
        };
        Board board = new Board(3);
        Game game = new Game(board, new CounterWinChecker(3));

        MoveResult last = null;
        for (int[] cell : moves) {
            last = game.play(game.turn(), cell[0], cell[1]);
        }
        System.out.println(board.render("    "));
        System.out.println("  cells filled = " + board.filled()
                + "   winner = " + game.winner()
                + "   last move status = " + last.status());
    }

    // ------------------------------------------------------------------ 4

    private static void scenario4_invalidMoves() {
        System.out.println();
        System.out.println("== 4. moves the board refuses ==");

        Board board = new Board(3);
        Game game = new Game(board, new CounterWinChecker(3));

        System.out.println("  " + game.play(Mark.X, 1, 1));
        System.out.println("  " + game.play(Mark.O, 1, 1));
        System.out.println("  " + game.play(Mark.O, 3, 0));
        System.out.println("  " + game.play(Mark.O, -1, 2));
        System.out.println("  " + game.play(Mark.X, 0, 0));
        System.out.println("  it is still " + game.turn() + "'s turn, and " + board.filled()
                + " cell(s) are filled - a rejected move changes nothing");
    }

    // ------------------------------------------------------------------ 5

    private static void scenario5_fourByFour() {
        System.out.println();
        System.out.println("== 5. exactly the same classes, 4x4, win length 4 ==");

        int[][] moves = {
            { 0, 0 }, { 0, 1 }, { 1, 1 }, { 0, 2 }, { 2, 2 }, { 0, 3 }, { 3, 3 }
        };
        Board board = new Board(4);
        CounterWinChecker checker = new CounterWinChecker(4);
        Game game = new Game(board, checker);

        for (int[] cell : moves) {
            System.out.println("  " + game.play(game.turn(), cell[0], cell[1]));
        }
        System.out.println(board.render("    "));
        System.out.println("  winner = " + game.winner()
                + "   board cells read by the checker : " + checker.cellReads());
    }

    // ------------------------------------------------------------------ 6

    private static void scenario6_bots() {
        System.out.println();
        System.out.println("== 6. two strategies behind one interface ==");

        MoveStrategy x = new RandomBot(42);
        MoveStrategy o = new BlockingBot(42);
        System.out.println("  X = " + x.name());
        System.out.println("  O = " + o.name());

        Board board = new Board(3);
        Game game = new Game(board, new CounterWinChecker(3));

        while (!game.isOver()) {
            MoveStrategy current = game.turn() == Mark.X ? x : o;
            MoveResult result = game.playTurn(current);
            String why = (current instanceof BlockingBot bot) ? "  [" + bot.lastReason() + "]" : "";
            System.out.println("    " + pad(current.name(), 22) + pad(result.toString(), 40) + why);
        }
        System.out.println(board.render("    "));
        System.out.println("  winner = " + (game.winner() == null ? "nobody (draw)" : game.winner()));
    }

    // ------------------------------------------------------------------ 7

    private static void scenario7_series() {
        System.out.println();
        System.out.println("== 7. eight seeded games, random vs blocking ==");

        int randomWins = 0;
        int blockingWins = 0;
        int draws = 0;

        for (long seed = 1; seed <= 8; seed++) {
            MoveStrategy x = new RandomBot(seed);
            MoveStrategy o = new BlockingBot(seed);
            Game game = new Game(new Board(3), new CounterWinChecker(3));

            while (!game.isOver()) {
                game.playTurn(game.turn() == Mark.X ? x : o);
            }
            if (game.winner() == Mark.X) {
                randomWins++;
            } else if (game.winner() == Mark.O) {
                blockingWins++;
            } else {
                draws++;
            }
            System.out.println("    seed " + seed + " -> "
                    + (game.winner() == null ? "draw" : game.winner() + " wins"));
        }
        System.out.println("  RandomBot " + randomWins
                + " / BlockingBot " + blockingWins
                + " / draws " + draws
                + "   - same Game, same Board, one line swapped");
    }

    private static String pad(String s, int width) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
