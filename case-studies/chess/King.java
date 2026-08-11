import java.util.ArrayList;
import java.util.List;

class King extends Piece {
    private static final int[][] OFFSETS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public King(Color color, Position position) {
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
