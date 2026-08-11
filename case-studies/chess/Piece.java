import java.util.List;

abstract class Piece {
    protected final Color color;
    protected Position position;

    public Piece(Color color, Position position) {
        this.color = color;
        this.position = position;
    }

    public abstract List<Position> validMoves(Board board);

    public boolean canMoveTo(Position target, Board board) {
        return validMoves(board).contains(target);
    }

    public Color getColor() { return color; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    @Override
    public String toString() {
        return color + " " + getClass().getSimpleName() + " at " + position;
    }
}
