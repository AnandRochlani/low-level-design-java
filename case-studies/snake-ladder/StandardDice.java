import java.util.Random;

/** N fair six-sided dice. Seeded, so every run of the demo is identical. */
public final class StandardDice implements Dice {

    private final int count;
    private final Random random;

    public StandardDice(int count, long seed) {
        if (count < 1) {
            throw new IllegalArgumentException("need at least one die");
        }
        this.count = count;
        this.random = new Random(seed);
    }

    @Override
    public int roll() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            total += 1 + random.nextInt(6);
        }
        return total;
    }

    @Override
    public String describe() {
        return count + "d6 fair (seeded)";
    }
}
