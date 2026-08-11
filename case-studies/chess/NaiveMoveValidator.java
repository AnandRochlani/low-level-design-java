/**
 * THE DELIBERATE WRONG TURN.
 *
 * One method that knows every piece type. This is what most candidates
 * write in the first ten minutes, and it is what the interviewer is
 * waiting for. Kept here on purpose so the demo can break it.
 */
class NaiveMoveValidator {

    public static boolean isValidMove(Board board, Piece piece, Position to) {
        if (!board.isWithinBounds(to)) return false;
        if (board.isOccupiedByAlly(to, piece.getColor())) return false;

        int dr = to.getRow() - piece.getPosition().getRow();
        int dc = to.getCol() - piece.getPosition().getCol();

        if (piece instanceof Knight) {
            return Math.abs(dr) + Math.abs(dc) == 3;
        } else if (piece instanceof Rook) {
            return dr == 0 || dc == 0;
        } else if (piece instanceof Bishop) {
            return Math.abs(dr) == Math.abs(dc);
        } else if (piece instanceof Queen) {
            return dr == 0 || dc == 0 || Math.abs(dr) == Math.abs(dc);
        } else if (piece instanceof King) {
            return Math.abs(dr) <= 1 && Math.abs(dc) <= 1;
        } else if (piece instanceof Pawn) {
            return dc == 0 && dr == 1;
        }
        return false;
    }
}
