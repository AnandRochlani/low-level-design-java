/**
 * The dumbest possible engine: take a piece if you can, otherwise play
 * the first legal move you find. A real engine would run minimax with
 * alpha-beta pruning behind exactly this same method - and Game would
 * still not care.
 */
class GreedyEngine implements MoveSource {

    @Override
    public Move nextMove(Board board, Color color) {
        Move fallback = null;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Position from = new Position(r, c);
                Piece piece = board.getPieceAt(from);
                if (piece == null || piece.getColor() != color) continue;

                for (Position to : piece.validMoves(board)) {
                    if (board.isOccupiedByEnemy(to, color)) {
                        return new Move(piece, from, to);
                    }
                    if (fallback == null) fallback = new Move(piece, from, to);
                }
            }
        }
        return fallback;
    }
}
