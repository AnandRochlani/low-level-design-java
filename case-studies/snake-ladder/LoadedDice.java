import java.util.Random;

/**
 * A crooked die: it lands on {@code favouredFace} {@code favourPercent}% of the time,
 * and rolls fair the rest of the time. Same interface, same game, different luck.
 */
public final class LoadedDice implements Dice {

    private final int favouredFace;
    private final int favourPercent;
    private final Random random;

    public LoadedDice(int favouredFace, int favourPercent, long seed) {
        if (favouredFace < 1 || favouredFace > 6) {
            throw new IllegalArgumentException("a die has faces 1..6, not " + favouredFace);
        }
        this.favouredFace = favouredFace;
        this.favourPercent = favourPercent;
        this.random = new Random(seed);
    }

    @Override
    public int roll() {
        if (random.nextInt(100) < favourPercent) {
            return favouredFace;
        }
        return 1 + random.nextInt(6);
    }

    @Override
    public String describe() {
        return "loaded d6 (" + favourPercent + "% " + favouredFace + "s)";
    }
}
