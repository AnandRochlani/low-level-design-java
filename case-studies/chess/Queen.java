import java.util.ArrayList;
import java.util.List;

class Queen extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Queen(Color color, Position position) {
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
        return moves;
    }
}
