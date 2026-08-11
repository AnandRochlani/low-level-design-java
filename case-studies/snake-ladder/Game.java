import java.util.ArrayList;
import java.util.List;

/**
 * The turn loop. It owns whose turn it is and when the game ends —
 * and it never prints. It returns what happened and lets the caller decide.
 */
public final class Game {

    /** Everything that happened in one turn. The whole UI is built from this. */
    public record Turn(Player player, int roll, int from, int to,
                       List<Jump> jumps, boolean overshoot, boolean win) {
    }

    private final Board board;
    private final Dice dice;
    private final List<Player> players;
    private int turnIndex;
    private Player winner;

    public Game(Board board, Dice dice, List<Player> players) {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("a game needs at least one player");
        }
        this.board = board;
        this.dice = dice;
        this.players = new ArrayList<>(players);
    }

    public boolean isOver() {
        return winner != null;
    }

    public Player winner() {
        return winner;
    }

    public List<Player> players() {
        return List.copyOf(players);
    }

    public String describeDice() {
        return dice.describe();
    }

    public Turn playTurn() {
        if (isOver()) {
            throw new IllegalStateException(winner.name() + " already won");
        }
        Player player = players.get(turnIndex);
        turnIndex = (turnIndex + 1) % players.size();

        int roll = dice.roll();
        int from = player.position();
        int target = from + roll;

        // Overshoot rule: you need the final square exactly, or you do not move.
        if (target > board.finalSquare()) {
            return new Turn(player, roll, from, from, List.of(), true, false);
        }

        List<Jump> fired = board.chainFrom(target);
        int landing = fired.isEmpty() ? target : fired.get(fired.size() - 1).end();
        player.moveTo(landing);

        boolean win = landing == board.finalSquare();
        if (win) {
            winner = player;
        }
        return new Turn(player, roll, from, landing, fired, false, win);
    }

    public List<Turn> playToFinish() {
        List<Turn> turns = new ArrayList<>();
        while (!isOver()) {
            turns.add(playTurn());
        }
        return turns;
    }
}
