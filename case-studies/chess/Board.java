class Board {
    private final Piece[][] grid;

    public Board() {
        this.grid = new Piece[8][8];
    }

    public Piece getPieceAt(Position pos) {
        return grid[pos.getRow()][pos.getCol()];
    }

    public void setPieceAt(Position pos, Piece piece) {
        grid[pos.getRow()][pos.getCol()] = piece;
    }

    public boolean isWithinBounds(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < 8
            && pos.getCol() >= 0 && pos.getCol() < 8;
    }

    public boolean isOccupiedByAlly(Position pos, Color color) {
        Piece piece = getPieceAt(pos);
        return piece != null && piece.getColor() == color;
    }

    public boolean isOccupiedByEnemy(Position pos, Color color) {
        Piece piece = getPieceAt(pos);
        return piece != null && piece.getColor() != color;
    }

    public boolean movePiece(Position from, Position to) {
        Piece piece = getPieceAt(from);
        if (piece == null) return false;
        if (!piece.validMoves(this).contains(to)) return false;

        setPieceAt(to, piece);
        setPieceAt(from, null);
        piece.setPosition(to);
        return true;
    }
}
