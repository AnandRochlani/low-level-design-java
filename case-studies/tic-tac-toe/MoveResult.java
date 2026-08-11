/** Every outcome of one attempted move — accepted or refused, in one place. */
enum MoveStatus {
    OK,
    WIN,
    DRAW,
    OUT_OF_BOUNDS,
    OCCUPIED,
    NOT_YOUR_TURN,
    GAME_OVER
}

/** What happened when someone tried to play a cell. */
public record MoveResult(MoveStatus status, Mark mark, int row, int col, String note) {

    public boolean accepted() {
        return status == MoveStatus.OK || status == MoveStatus.WIN || status == MoveStatus.DRAW;
    }

    @Override
    public String toString() {
        String cell = "(" + row + "," + col + ")";
        return switch (status) {
            case OK    -> mark + " " + cell + "  " + note;
            case WIN   -> mark + " " + cell + "  " + note + "   -> " + mark + " WINS";
            case DRAW  -> mark + " " + cell + "  " + note + "   -> DRAW";
            default    -> "REJECTED " + cell + " : " + status + " (" + note + ")";
        };
    }
}
