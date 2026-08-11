import java.util.ArrayList;
import java.util.List;

/**
 * Fairy-chess piece: moves like a Rook AND like a Knight.
 * Exists to prove one thing — adding it touches NOTHING else.
 */
class Chancellor extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };
    private static final int[][] OFFSETS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
        {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Chancellor(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> validMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        for (int[] dir : DIRECTIONS) {
            int r = position.getRow() + dir[0];
            int c = position.getCol() + dir[1];
            while (board.isWithinBounds(new Position(r, c))) {
                Position target = new Position(r, c);
                if (board.isOccupiedByAlly(target, color)) {
                    break;
                }
                moves.add(target);
                if (board.isOccupiedByEnemy(target, color)) {
                    break;
                }
                r += dir[0];
                c += dir[1];
            }
        }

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
