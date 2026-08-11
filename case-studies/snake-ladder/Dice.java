/** The only source of randomness in the game, behind one method. */
public interface Dice {

    /** Total pips for one throw. */
    int roll();

    /** Human-readable name for the demo transcript. */
    String describe();
}
