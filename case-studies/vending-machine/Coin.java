/** The only coins this machine accepts. Value is in paise so we never touch floating point. */
public enum Coin {
    ONE(100), TWO(200), FIVE(500), TEN(1000);

    private final int paise;

    Coin(int paise) {
        this.paise = paise;
    }

    public int paise() {
        return paise;
    }
}
