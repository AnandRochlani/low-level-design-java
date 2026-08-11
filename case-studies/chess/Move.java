/**
 * A move as an OBJECT — the Command pattern, chess flavoured.
 *
 * The whole lesson is in two fields: `captured` and `promotedTo`.
 * A move is not "from -> to". A move is "from -> to, and here is
 * everything the board lost when I did it". Without that, undo lies.
 */
class Move {
    private final Piece piece;
    private final Position from;
    private final Position to;

    private Piece captured;    // filled in by execute(); null when nothing was taken
    private Piece promotedTo;  // filled in by execute(); null for ordinary moves

    public Move(Piece piece, Position from, Position to) {
        this.piece = piece;
        this.from = from;
        this.to = to;
    }

    /** Returns false if the piece itself says the shape is wrong. */
    public boolean execute(Board board) {
        if (!piece.canMoveTo(to, board)) return false;

        captured = board.getPieceAt(to);
        board.setPieceAt(to, piece);
        board.setPieceAt(from, null);
        piece.setPosition(to);

        // Promotion is NOT a movement rule - it is a board mutation after
        // the move. That is why it lives here and not inside Pawn.
        boolean lastRank = to.getRow() == 0 || to.getRow() == 7;
        if (lastRank && piece instanceof Pawn) {
            promotedTo = new Queen(piece.getColor(), to);
            board.setPieceAt(to, promotedTo);
        }
        return true;
    }

    public void undo(Board board) {
        board.setPieceAt(from, piece);
        piece.setPosition(from);
        board.setPieceAt(to, captured);          // null restores an empty square
        if (captured != null) captured.setPosition(to);
    }

    /** Algebraic-ish notation. The same object that powers undo powers PGN. */
    public String notation() {
        String tag = tagFor(piece);
        String take = captured == null ? "" : "x";
        String promo = promotedTo == null ? "" : "=Q";
        return tag + take + square(to) + promo;
    }

    private static String tagFor(Piece p) {
        String name = p.getClass().getSimpleName();
        return switch (name) {
            case "Pawn" -> "";
            case "Knight" -> "N";
            default -> name.substring(0, 1);
        };
    }

    private static String square(Position p) {
        return "" + (char) ('a' + p.getCol()) + (p.getRow() + 1);
    }

    public Piece getPiece() { return piece; }
    public Position getFrom() { return from; }
    public Position getTo() { return to; }
    public Piece getCaptured() { return captured; }
    public Piece getPromotedTo() { return promotedTo; }

    @Override
    public String toString() {
        return square(from) + "-" + square(to);
    }
}
