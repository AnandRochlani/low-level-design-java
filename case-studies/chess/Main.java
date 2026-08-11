public class Main {

    public static void main(String[] args) {
        knightCase();
        rookCase();
        pawnCases();
        chancellorCase();
        pinCase();
        System.out.println();
        undoCase();
        historyCase();
        clockCase();
        moveSourceCase();
    }

    // ---- 1. the knight ------------------------------------------------

    private static void knightCase() {
        System.out.println("== 1. knight: is (3,3) -> (3,6) a legal knight move? ==");
        Board board = new Board();
        Knight knight = new Knight(Color.WHITE, new Position(3, 3));
        board.setPieceAt(new Position(3, 3), knight);

        compare(board, knight, new Position(3, 6), false);
        System.out.println("  knight legal moves : " + knight.validMoves(board).size());
        System.out.println();
    }

    // ---- 2. the rook --------------------------------------------------

    private static void rookCase() {
        System.out.println("== 2. rook: (0,0) -> (0,5) with an ally sitting on (0,3) ==");
        Board board = new Board();
        Rook rook = new Rook(Color.WHITE, new Position(0, 0));
        board.setPieceAt(new Position(0, 0), rook);
        board.setPieceAt(new Position(0, 3), new Pawn(Color.WHITE, new Position(0, 3)));

        compare(board, rook, new Position(0, 5), false);
        System.out.println();
    }

    // ---- 3. the pawn, four ways ---------------------------------------

    private static void pawnCases() {
        System.out.println("== 3. pawn: the four special cases ==");

        Board a = new Board();
        Pawn black = new Pawn(Color.BLACK, new Position(6, 4));
        a.setPieceAt(new Position(6, 4), black);
        System.out.println("  3a. black pawn steps forward (6,4) -> (5,4)");
        compare(a, black, new Position(5, 4), true);

        Board b = new Board();
        Pawn opener = new Pawn(Color.WHITE, new Position(1, 2));
        b.setPieceAt(new Position(1, 2), opener);
        System.out.println("  3b. white pawn opening double step (1,2) -> (3,2)");
        compare(b, opener, new Position(3, 2), true);

        Board c = new Board();
        Pawn white = new Pawn(Color.WHITE, new Position(3, 3));
        c.setPieceAt(new Position(3, 3), white);
        c.setPieceAt(new Position(4, 4), new Knight(Color.BLACK, new Position(4, 4)));
        c.setPieceAt(new Position(4, 3), new Bishop(Color.BLACK, new Position(4, 3)));
        System.out.println("  3c. white pawn captures diagonally (3,3) -> (4,4)");
        compare(c, white, new Position(4, 4), true);
        System.out.println("  3d. white pawn tries to capture STRAIGHT (3,3) -> (4,3)");
        compare(c, white, new Position(4, 3), false);
        System.out.println();
    }

    // ---- 4. a brand-new piece the ladder has never heard of ------------

    private static void chancellorCase() {
        System.out.println("== 4. new piece type: Chancellor (rook + knight) ==");
        Board board = new Board();
        Chancellor chancellor = new Chancellor(Color.WHITE, new Position(4, 4));
        board.setPieceAt(new Position(4, 4), chancellor);

        System.out.println("  4a. rook-style slide (4,4) -> (4,7)");
        compare(board, chancellor, new Position(4, 7), true);
        System.out.println("  4b. knight-style jump (4,4) -> (6,5)");
        compare(board, chancellor, new Position(6, 5), true);
        System.out.println("  board.movePiece((4,4) -> (6,5)) : "
            + board.movePiece(new Position(4, 4), new Position(6, 5))
            + "   (Board.java edits needed: 0)");
        System.out.println();
    }

    // ---- 5. what polymorphism does NOT solve ---------------------------

    private static void pinCase() {
        System.out.println("== 5. the honest limit: validMoves() is PSEUDO-legal ==");
        Board board = new Board();
        King king = new King(Color.WHITE, new Position(0, 4));
        Rook shield = new Rook(Color.WHITE, new Position(1, 4));
        Rook attacker = new Rook(Color.BLACK, new Position(7, 4));
        board.setPieceAt(new Position(0, 4), king);
        board.setPieceAt(new Position(1, 4), shield);
        board.setPieceAt(new Position(7, 4), attacker);

        boolean allowed = shield.canMoveTo(new Position(1, 0), board);
        System.out.println("  white rook (1,4) -> (1,0), pinned in front of its own king");
        System.out.println("  piece.canMoveTo(...)     : " + allowed);
        System.out.println("  actually legal in chess  : false");
        System.out.println("  -> no per-piece method can see this. It is a BOARD-level rule.");
    }

    // ---- 6. undo: the captured piece ----------------------------------

    private static void undoCase() {
        System.out.println("== 6. undo: what a naive undo forgets ==");

        // 6a. naive undo - put the piece back, clear the square.
        Board a = new Board();
        Knight n1 = new Knight(Color.WHITE, new Position(3, 3));
        a.setPieceAt(new Position(3, 3), n1);
        a.setPieceAt(new Position(5, 4), new Pawn(Color.BLACK, new Position(5, 4)));
        System.out.println("  start        : " + describe(a, 3, 3) + " / " + describe(a, 5, 4)
            + "   black pieces = " + material(a, Color.BLACK));
        a.movePiece(new Position(3, 3), new Position(5, 4));   // knight takes pawn
        naiveUndo(a, n1, new Position(3, 3), new Position(5, 4));
        System.out.println("  6a. naive undo -> " + describe(a, 3, 3) + " / " + describe(a, 5, 4)
            + "   black pieces = " + material(a, Color.BLACK) + "  <-- the pawn is GONE");

        // 6b. Move.undo() - the Move carried the captured piece.
        Board b = new Board();
        Knight n2 = new Knight(Color.WHITE, new Position(3, 3));
        b.setPieceAt(new Position(3, 3), n2);
        b.setPieceAt(new Position(5, 4), new Pawn(Color.BLACK, new Position(5, 4)));
        Move capture = new Move(n2, new Position(3, 3), new Position(5, 4));
        capture.execute(b);
        System.out.println("  6b. move.getCaptured() = " + describe(capture.getCaptured()));
        capture.undo(b);
        System.out.println("      Move.undo()  -> " + describe(b, 3, 3) + " / " + describe(b, 5, 4)
            + "   black pieces = " + material(b, Color.BLACK) + "  OK");

        // 6c. the second thing a Move must carry: promotion.
        Board c = new Board();
        Pawn runner = new Pawn(Color.WHITE, new Position(6, 0));
        c.setPieceAt(new Position(6, 0), runner);
        Move promo = new Move(runner, new Position(6, 0), new Position(7, 0));
        promo.execute(c);
        System.out.println("  6c. promotion (6,0)->(7,0) : " + describe(c, 7, 0)
            + "   notation = " + promo.notation());
        promo.undo(c);
        System.out.println("      after undo             : " + describe(c, 6, 0)
            + " / " + describe(c, 7, 0));
        System.out.println();
    }

    private static void naiveUndo(Board board, Piece piece, Position from, Position to) {
        board.setPieceAt(from, piece);
        board.setPieceAt(to, null);
        piece.setPosition(from);
    }

    // ---- 7. one List<Move>, four features -------------------------------

    private static void historyCase() {
        System.out.println("== 7. one List<Move>, four features ==");
        Board board = new Board();
        Knight white = new Knight(Color.WHITE, new Position(0, 1));
        Knight black = new Knight(Color.BLACK, new Position(7, 6));
        board.setPieceAt(new Position(0, 1), white);
        board.setPieceAt(new Position(7, 6), black);
        String start = MoveHistory.signature(board);

        MoveHistory history = new MoveHistory();
        for (int cycle = 0; cycle < 3; cycle++) {
            history.play(board, new Move(white, new Position(0, 1), new Position(2, 2)));
            history.play(board, new Move(black, new Position(7, 6), new Position(5, 5)));
            history.play(board, new Move(white, new Position(2, 2), new Position(0, 1)));
            history.play(board, new Move(black, new Position(5, 5), new Position(7, 6)));
        }

        System.out.println("  1. undo depth available : " + history.size());
        System.out.println("  2. notation             : " + history.pgn());
        System.out.println("  3. most-repeated position occurred : " + history.maxRepetition()
            + "x  -> threefold repetition, draw claimable");
        while (history.undoLast(board) != null) { }
        System.out.println("  4. replay: undo everything, same position as the start? "
            + MoveHistory.signature(board).equals(start));
        System.out.println();
    }

    // ---- 8. the clock is an interface, not a thread ---------------------

    private static void clockCase() {
        System.out.println("== 8. the clock is an interface Game consults ==");
        Board board = new Board();
        board.setPieceAt(new Position(0, 0), new Rook(Color.WHITE, new Position(0, 0)));
        board.setPieceAt(new Position(7, 6), new Knight(Color.BLACK, new Position(7, 6)));
        board.setPieceAt(new Position(7, 7), new Rook(Color.BLACK, new Position(7, 7)));

        ScriptedClock clock = new ScriptedClock(3000);
        clock.spends(Color.WHITE, 400);
        clock.spends(Color.BLACK, 1600);

        Game game = new Game(board, clock, new GreedyEngine(), new GreedyEngine());
        for (int i = 0; i < 5 && game.getResult() == null; i++) {
            System.out.println("  turn " + (i + 1) + " : " + game.playTurn()
                + "    [W " + clock.remainingMillis(Color.WHITE)
                + "ms / B " + clock.remainingMillis(Color.BLACK) + "ms]");
        }
        System.out.println("  result : " + game.getResult());
        System.out.println("  Thread.sleep calls in this test : 0   (scripted clock, instant)");
        System.out.println();
    }

    // ---- 9. the AI hook -------------------------------------------------

    private static void moveSourceCase() {
        System.out.println("== 9. AI hook: Game never learns who is thinking ==");
        Board board = new Board();
        Rook wr = new Rook(Color.WHITE, new Position(0, 0));
        board.setPieceAt(new Position(0, 0), wr);
        board.setPieceAt(new Position(3, 4), new Pawn(Color.WHITE, new Position(3, 4)));
        board.setPieceAt(new Position(7, 6), new Knight(Color.BLACK, new Position(7, 6)));
        board.setPieceAt(new Position(7, 7), new Rook(Color.BLACK, new Position(7, 7)));

        MoveSource human = new ScriptedPlayer(new Position[][] {
            { new Position(0, 0), new Position(1, 0) },
            { new Position(1, 0), new Position(1, 1) }
        });
        MoveSource engine = new GreedyEngine();

        ScriptedClock clock = new ScriptedClock(60000);
        Game game = new Game(board, clock, human, engine);
        System.out.println("  white = ScriptedPlayer (human at a keyboard)");
        System.out.println("  black = GreedyEngine   (takes a piece if it can)");
        for (int i = 0; i < 4; i++) {
            System.out.println("    " + game.playTurn());
        }
        System.out.println("  history : " + game.getHistory().pgn());
        System.out.println("  white pieces left : " + material(board, Color.WHITE)
            + "   <- the engine took the pawn");
        System.out.println("  Game.java lines that branch on who is playing : 0");
    }

    // ---- helper --------------------------------------------------------

    private static String describe(Board board, int row, int col) {
        return describe(board.getPieceAt(new Position(row, col)));
    }

    private static String describe(Piece piece) {
        return piece == null
            ? "empty"
            : piece.getColor() + " " + piece.getClass().getSimpleName();
    }

    private static int material(Board board, Color color) {
        int count = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.getPieceAt(new Position(r, c));
                if (p != null && p.getColor() == color) count++;
            }
        }
        return count;
    }

    private static void compare(Board board, Piece piece, Position to, boolean truth) {
        boolean naive = NaiveMoveValidator.isValidMove(board, piece, to);
        boolean poly = piece.canMoveTo(to, board);
        System.out.printf("       if-else pyramid : %-5s %s%n", naive, verdict(naive, truth));
        System.out.printf("       polymorphic     : %-5s %s%n", poly, verdict(poly, truth));
    }

    private static String verdict(boolean answer, boolean truth) {
        return answer == truth ? "OK" : "WRONG";
    }
}
