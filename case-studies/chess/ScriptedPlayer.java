/**
 * Stands in for a human at a keyboard: replays a fixed list of moves.
 */
class ScriptedPlayer implements MoveSource {

    private final Position[][] script;
    private int index = 0;

    public ScriptedPlayer(Position[][] script) {
        this.script = script;
    }

    @Override
    public Move nextMove(Board board, Color color) {
        if (index >= script.length) return null;
        Position[] step = script[index++];
        Piece piece = board.getPieceAt(step[0]);
        return piece == null ? null : new Move(piece, step[0], step[1]);
    }
}
