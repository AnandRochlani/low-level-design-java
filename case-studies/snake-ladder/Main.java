import java.util.ArrayList;
import java.util.List;

public class Main {

    /**
     * The demo board: 30 squares so a whole game fits on one screen.
     * Ladders and snakes are the same list — only the sign differs.
     */
    private static final List<Jump> DEMO_JUMPS = List.of(
            new Jump(3, 11),    // ladder
            new Jump(6, 17),    // ladder
            new Jump(9, 14),    // ladder, and 14 is a snake's head -> chained jump
            new Jump(21, 29),   // ladder
            new Jump(14, 4),    // snake
            new Jump(24, 12),   // snake
            new Jump(27, 8));   // snake

    public static void main(String[] args) {

        Board board = new Board(30, DEMO_JUMPS);
        System.out.println("Board: " + board.finalSquare() + " squares, " + board.jumpCount() + " jumps");

        // ---------------------------------------------------------------- 1
        System.out.println("== 1. a full game to a win, two players, dice seeded 42 ==");
        Game game = new Game(board,
                new StandardDice(1, 42),
                List.of(new Player("Asha"), new Player("Bruno")));
        System.out.println("  dice: " + game.describeDice());
        List<Game.Turn> turns = game.playToFinish();
        for (Game.Turn turn : turns) {
            System.out.println(line(turn));
        }
        System.out.println("  winner: " + game.winner().name() + " in " + turns.size() + " turns");

        // ---------------------------------------------------------------- 2
        System.out.println("== 2. one turn, two jumps: a ladder that drops you on a snake ==");
        Game chained = new Game(board,
                new ScriptedDice(2),
                List.of(new Player("Asha", 7)));
        System.out.println(line(chained.playTurn()));

        // ---------------------------------------------------------------- 3
        System.out.println("== 3. overshoot: you need square 30 exactly ==");
        Game endgame = new Game(board,
                new ScriptedDice(5, 4, 2),
                List.of(new Player("Bruno", 28)));
        System.out.println(line(endgame.playTurn()));
        System.out.println(line(endgame.playTurn()));
        System.out.println(line(endgame.playTurn()));

        // ---------------------------------------------------------------- 4
        System.out.println("== 4. same game, crooked dice, swapped through the same interface ==");
        Game crooked = new Game(board,
                new LoadedDice(6, 70, 42),
                List.of(new Player("Asha"), new Player("Bruno")));
        System.out.println("  dice: " + crooked.describeDice());
        List<Game.Turn> crookedTurns = crooked.playToFinish();
        for (Game.Turn turn : crookedTurns) {
            System.out.println(line(turn));
        }
        System.out.println("  winner: " + crooked.winner().name() + " in " + crookedTurns.size() + " turns"
                + "  (fair dice took " + turns.size() + ")");

        // ---------------------------------------------------------------- 5
        System.out.println("== 5. four players, same rules, nothing changed but the list ==");
        Game four = new Game(board,
                new StandardDice(1, 42),
                List.of(new Player("Asha"), new Player("Bruno"),
                        new Player("Chetan"), new Player("Divya")));
        List<Game.Turn> fourTurns = four.playToFinish();
        System.out.println("  " + fourTurns.size() + " turns, winner: " + four.winner().name());
        List<String> standings = new ArrayList<>();
        for (Player player : four.players()) {
            standings.add(player.toString());
        }
        System.out.println("  final positions: " + standings);

        // ---------------------------------------------------------------- 6
        System.out.println("== 6. a malformed board is refused at construction ==");
        try {
            new Board(30, List.of(new Jump(12, 25), new Jump(25, 12)));
        } catch (IllegalArgumentException e) {
            System.out.println("  rejected: " + e.getMessage());
        }
        try {
            new Board(30, List.of(new Jump(8, 21), new Jump(8, 2)));
        } catch (IllegalArgumentException e) {
            System.out.println("  rejected: " + e.getMessage());
        }
        try {
            new Board(30, List.of(new Jump(30, 12)));
        } catch (IllegalArgumentException e) {
            System.out.println("  rejected: " + e.getMessage());
        }
    }

    /** One printed line per turn. All the formatting lives here, none of it in Game. */
    private static String line(Game.Turn turn) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %-6s rolls %d   %3d -> %3d",
                turn.player().name(), turn.roll(), turn.from(), turn.to()));
        if (turn.overshoot()) {
            sb.append("   OVERSHOOT, stays put");
        }
        for (Jump jump : turn.jumps()) {
            sb.append("   ").append(jump.label()).append(" ")
              .append(jump.start()).append(" => ").append(jump.end());
        }
        if (turn.win()) {
            sb.append("   *** WINS ***");
        }
        return sb.toString();
    }
}
