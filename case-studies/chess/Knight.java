import java.util.ArrayList;
import java.util.List;

class Knight extends Piece {
    private static final int[][] OFFSETS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
        {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> validMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        for (int[] offset : OFFSETS) {
            Position target = new Position(
                position.getRow() + offset[0],
                position.getCol() + offset[1]
            );
            if (board.isWithinBounds(target) && !board.isOccupiedByAlly(target, color)) {
                moves.add(target);
            }
        }
        return moves;
    }
}
