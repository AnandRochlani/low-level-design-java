import java.util.ArrayList;
import java.util.List;

/**
 * ONE FIELD, FOUR FEATURES.
 *
 * The List<Move> you needed for undo also gives you notation, replay
 * and threefold-repetition detection. Nothing here required a single
 * edit to Board, Piece or any subclass.
 */
class MoveHistory {

    private final List<Move> moves = new ArrayList<>();
    private final List<String> positions = new ArrayList<>();

    public boolean play(Board board, Move move) {
        if (!move.execute(board)) return false;
        moves.add(move);
        positions.add(signature(board));
        return true;
    }

    public Move undoLast(Board board) {
        if (moves.isEmpty()) return null;
        Move last = moves.remove(moves.size() - 1);
        positions.remove(positions.size() - 1);
        last.undo(board);
        return last;
    }

    public int size() { return moves.size(); }

    /** Feature 2: notation. */
    public String pgn() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < moves.size(); i++) {
            if (i % 2 == 0) sb.append(1 + i / 2).append(". ");
            sb.append(moves.get(i).notation()).append(' ');
        }
        return sb.toString().trim();
    }

    /** Feature 4: how often the most-repeated position has occurred. */
    public int maxRepetition() {
        int best = 0;
        for (String p : positions) {
            int count = 0;
            for (String q : positions) {
                if (p.equals(q)) count++;
            }
            best = Math.max(best, count);
        }
        return best;
    }

    /** 64 characters. Uppercase = white. Built only from Board's public API. */
    public static String signature(Board board) {
        StringBuilder sb = new StringBuilder(64);
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.getPieceAt(new Position(r, c));
                sb.append(p == null ? '.' : glyph(p));
            }
        }
        return sb.toString();
    }

    private static char glyph(Piece p) {
        char ch = p instanceof Knight ? 'N' : p.getClass().getSimpleName().charAt(0);
        return p.getColor() == Color.WHITE
            ? Character.toUpperCase(ch)
            : Character.toLowerCase(ch);
    }
}
