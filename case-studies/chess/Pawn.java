import java.util.ArrayList;
import java.util.List;

class Pawn extends Piece {

    public Pawn(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> validMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int dir = (color == Color.WHITE) ? 1 : -1;
        int startRow = (color == Color.WHITE) ? 1 : 6;
        int row = position.getRow();
        int col = position.getCol();

        Position oneStep = new Position(row + dir, col);
        if (board.isWithinBounds(oneStep) && board.getPieceAt(oneStep) == null) {
            moves.add(oneStep);

            Position twoStep = new Position(row + 2 * dir, col);
            if (row == startRow
                && board.isWithinBounds(twoStep)
                && board.getPieceAt(twoStep) == null) {
                moves.add(twoStep);
            }
        }

        for (int side : new int[] { -1, 1 }) {
            Position diagonal = new Position(row + dir, col + side);
            if (board.isWithinBounds(diagonal)
                && board.isOccupiedByEnemy(diagonal, color)) {
                moves.add(diagonal);
            }
        }

        return moves;
    }
}
