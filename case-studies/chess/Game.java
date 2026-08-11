import java.util.EnumMap;
import java.util.Map;

/**
 * The same Game from the code lecture, grown by the four follow-ups:
 * a MoveHistory (undo + PGN + repetition), a Clock it consults, and a
 * MoveSource per side (human or engine - Game cannot tell).
 *
 * Notice what is NOT here: any knowledge of how a piece moves.
 */
class Game {

    private final Board board;
    private final Clock clock;
    private final MoveHistory history = new MoveHistory();
    private final Map<Color, MoveSource> players = new EnumMap<>(Color.class);

    private Color currentTurn = Color.WHITE;
    private String result;

    public Game(Board board, Clock clock, MoveSource white, MoveSource black) {
        this.board = board;
        this.clock = clock;
        players.put(Color.WHITE, white);
        players.put(Color.BLACK, black);
    }

    public boolean makeMove(Position from, Position to) {
        Piece piece = board.getPieceAt(from);
        if (piece == null) return false;
        return apply(new Move(piece, from, to));
    }

    /** One turn, driven by whoever is sitting behind the MoveSource. */
    public String playTurn() {
        if (result != null) return result;
        MoveSource source = players.get(currentTurn);
        Move move = source == null ? null : source.nextMove(board, currentTurn);
        if (move == null) {
            result = currentTurn + " has no move";
            return result;
        }
        Color mover = currentTurn;
        return apply(move) ? mover + "  " + move.notation() : "illegal move refused";
    }

    private boolean apply(Move move) {
        if (result != null) return false;
        if (move.getPiece().getColor() != currentTurn) return false;

        clock.startTurn(currentTurn);
        if (!history.play(board, move)) return false;
        clock.endTurn(currentTurn);

        // Timeout is a game-ending condition, checked in the same place
        // checkmate would be checked: right after the move lands.
        if (clock.hasExpired(currentTurn)) {
            result = currentTurn + " loses on time";
            return true;
        }
        currentTurn = currentTurn.opposite();
        return true;
    }

    public boolean undoLastMove() {
        Move undone = history.undoLast(board);
        if (undone == null) return false;
        currentTurn = undone.getPiece().getColor();
        result = null;
        return true;
    }

    public MoveHistory getHistory() { return history; }
    public Color getCurrentTurn() { return currentTurn; }
    public String getResult() { return result; }
}
